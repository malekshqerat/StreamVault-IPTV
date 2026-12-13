package com.streamvault.feature.playback.player.beout

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.domain.model.Channel
import com.streamvault.domain.model.Result
import com.streamvault.domain.repository.ChannelRepository
import com.streamvault.player.PlaybackState
import com.streamvault.player.PlayerEngine
import com.streamvault.player.di.AuxiliaryPlayerEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Provider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** beOUT: state of "sound from another channel". [offsetMs] > 0 means the sound is held back. */
data class AudioSwapUiState(
    val videoChannelId: Long,
    val videoChannelName: String,
    val audioChannelId: Long,
    val audioChannelName: String,
    val offsetMs: Int = 0,
    val status: Status = Status.CONNECTING,
    val showSync: Boolean = true
) {
    enum class Status { CONNECTING, PLAYING, ERROR }
}

/**
 * Plain timing rules, tested on the JVM. Two live streams are never in step, and a live stream cannot be moved
 * forward, so the earlier one is held back: holding a stream for N ms (pause, keep buffering, resume) makes it
 * N ms later. Moving the sound later holds the sound; moving it earlier holds the picture.
 */
object AudioSwapSyncLogic {
    const val LIMIT_MS = 15_000
    const val FINE_STEP_MS = 100
    const val COARSE_STEP_MS = 1_000

    fun clamp(offsetMs: Int): Int = offsetMs.coerceIn(-LIMIT_MS, LIMIT_MS)

    /** The next hold to apply: (true = hold the sound, false = hold the picture) and how long, or null when in step. */
    fun nextHold(appliedMs: Int, targetMs: Int): Pair<Boolean, Int>? {
        val diff = targetMs - appliedMs
        if (diff == 0) return null
        return if (diff > 0) true to diff else false to -diff
    }
}

/**
 * beOUT: plays the sound of another live channel over the current picture (for example an Arabic
 * commentary over a 4K picture). The other channel runs on the auxiliary engine with its picture
 * switched off; the current channel is muted. The timing is kept for each pair of channels.
 */
@HiltViewModel
class BeoutAudioSwapViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    @AuxiliaryPlayerEngine private val auxiliaryEngineProvider: Provider<PlayerEngine>,
    private val channelRepository: ChannelRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<AudioSwapUiState?>(null)
    val state: StateFlow<AudioSwapUiState?> = _state.asStateFlow()

    private val _pickerOpen = MutableStateFlow(false)
    /** The channel picker for the sound is open. */
    val pickerOpen: StateFlow<Boolean> = _pickerOpen.asStateFlow()

    fun openPicker() { _pickerOpen.value = true }
    fun closePicker() { _pickerOpen.value = false }

    private var mainEngine: PlayerEngine? = null
    private var swapEngine: PlayerEngine? = null
    private var appliedMs = 0
    private var job: Job? = null
    private var adjustJob: Job? = null

    private val prefs by lazy { appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    private fun key(videoId: Long, audioId: Long) = "${videoId}_$audioId"

    fun start(main: PlayerEngine, videoChannel: Channel, audioChannel: Channel) {
        stop()
        val engine = auxiliaryEngineProvider.get()
        engine.setVideoDisabled(true)
        engine.setAudioVideoSyncEnabled(false)
        mainEngine = main
        swapEngine = engine
        appliedMs = 0
        _state.value = AudioSwapUiState(
            videoChannelId = videoChannel.id,
            videoChannelName = videoChannel.name,
            audioChannelId = audioChannel.id,
            audioChannelName = audioChannel.name,
            offsetMs = prefs.getInt(key(videoChannel.id, audioChannel.id), 0)
        )
        main.setVolume(0f)
        job = viewModelScope.launch {
            val info = when (val result = channelRepository.getStreamInfo(audioChannel)) {
                is Result.Success -> result.data
                else -> null
            }
            if (info == null) {
                fail()
                return@launch
            }
            val prepared = runCatching {
                engine.prepare(info)
                engine.play()
            }.isSuccess
            if (!prepared) {
                fail()
                return@launch
            }
            engine.playbackState.collect { playback ->
                val current = _state.value ?: return@collect
                when (playback) {
                    PlaybackState.READY -> if (current.status != AudioSwapUiState.Status.PLAYING) {
                        _state.value = current.copy(status = AudioSwapUiState.Status.PLAYING)
                        // the saved timing for this pair is applied once the sound has started
                        applyOffset()
                    }
                    PlaybackState.ERROR -> fail()
                    else -> Unit
                }
            }
        }
    }

    private fun fail() {
        _state.value = _state.value?.copy(status = AudioSwapUiState.Status.ERROR)
        mainEngine?.setVolume(1f)
    }

    /** Moves the sound later (+) or earlier (-) by [deltaMs]; the value is kept for this pair of channels. */
    fun nudge(deltaMs: Int) {
        val current = _state.value ?: return
        val target = AudioSwapSyncLogic.clamp(current.offsetMs + deltaMs)
        _state.value = current.copy(offsetMs = target)
        prefs.edit().putInt(key(current.videoChannelId, current.audioChannelId), target).apply()
        if (current.status == AudioSwapUiState.Status.PLAYING) applyOffset()
    }

    private fun applyOffset() {
        if (adjustJob?.isActive == true) return
        adjustJob = viewModelScope.launch {
            while (true) {
                val target = _state.value?.offsetMs ?: break
                val (holdSound, ms) = AudioSwapSyncLogic.nextHold(appliedMs, target) ?: break
                val held = if (holdSound) swapEngine else mainEngine
                held?.pause()
                delay(ms.toLong())
                held?.play()
                appliedMs += if (holdSound) ms else -ms
            }
        }
    }

    fun setSyncVisible(visible: Boolean) {
        _state.value = _state.value?.copy(showSync = visible)
    }

    /** Back to the channel's own sound. */
    fun stop(resumeMain: Boolean = true) {
        val wasActive = _state.value != null || swapEngine != null
        job?.cancel()
        adjustJob?.cancel()
        job = null
        adjustJob = null
        swapEngine?.let { engine ->
            runCatching { engine.stop() }
            runCatching { engine.release() }
        }
        swapEngine = null
        appliedMs = 0
        _state.value = null
        if (wasActive && resumeMain) {
            mainEngine?.let { main ->
                runCatching { main.play() }
                runCatching { main.setVolume(1f) }
            }
        }
        mainEngine = null
    }

    override fun onCleared() {
        stop(resumeMain = false)
        super.onCleared()
    }

    private companion object {
        const val PREFS = "beout_audio_swap"
    }
}
