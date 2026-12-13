package com.streamvault.app.ui.screens.player

import androidx.lifecycle.viewModelScope
import com.streamvault.domain.model.Channel
import com.streamvault.domain.model.Result
import com.streamvault.player.PlaybackState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** beOUT 1.10: state of "sound from another channel". [offsetMs] > 0 means the sound is held back. */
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

fun PlayerViewModel.startAudioSwap(videoChannel: Channel, audioChannel: Channel) {
    stopAudioSwap()
    val engine = auxiliaryEngineProvider.get()
    engine.setVideoDisabled(true)
    engine.setAudioVideoSyncEnabled(false)
    audioSwapEngine = engine
    audioSwapAppliedMs = 0
    val saved = AudioSwapOffsets.get(videoChannel.id, audioChannel.id)
    _audioSwap.value = AudioSwapUiState(
        videoChannelId = videoChannel.id,
        videoChannelName = videoChannel.name,
        audioChannelId = audioChannel.id,
        audioChannelName = audioChannel.name,
        offsetMs = saved
    )
    playerEngine.setVolume(0f)
    audioSwapJob = viewModelScope.launch {
        val info = when (val result = channelRepository.getStreamInfo(audioChannel)) {
            is Result.Success -> result.data
            else -> null
        }
        if (info == null) {
            _audioSwap.value = _audioSwap.value?.copy(status = AudioSwapUiState.Status.ERROR)
            playerEngine.setVolume(1f)
            return@launch
        }
        runCatching {
            engine.prepare(info)
            engine.play()
        }.onFailure {
            _audioSwap.value = _audioSwap.value?.copy(status = AudioSwapUiState.Status.ERROR)
            playerEngine.setVolume(1f)
            return@launch
        }
        engine.playbackState.collect { state ->
            val current = _audioSwap.value ?: return@collect
            when (state) {
                PlaybackState.READY -> if (current.status != AudioSwapUiState.Status.PLAYING) {
                    _audioSwap.value = current.copy(status = AudioSwapUiState.Status.PLAYING)
                    // the saved timing for this pair is applied once the sound has started
                    applyAudioSwapOffset()
                }
                PlaybackState.ERROR -> {
                    _audioSwap.value = current.copy(status = AudioSwapUiState.Status.ERROR)
                    playerEngine.setVolume(1f)
                }
                else -> Unit
            }
        }
    }
}

/** Moves the sound later (+) or earlier (−) by [deltaMs]; the value is kept for this pair of channels. */
fun PlayerViewModel.nudgeAudioSwap(deltaMs: Int) {
    val state = _audioSwap.value ?: return
    val target = AudioSwapSyncLogic.clamp(state.offsetMs + deltaMs)
    _audioSwap.value = state.copy(offsetMs = target)
    AudioSwapOffsets.save(state.videoChannelId, state.audioChannelId, target)
    if (state.status == AudioSwapUiState.Status.PLAYING) applyAudioSwapOffset()
}

private fun PlayerViewModel.applyAudioSwapOffset() {
    if (audioSwapAdjustJob?.isActive == true) return
    audioSwapAdjustJob = viewModelScope.launch {
        while (true) {
            val target = _audioSwap.value?.offsetMs ?: break
            val (holdSound, ms) = AudioSwapSyncLogic.nextHold(audioSwapAppliedMs, target) ?: break
            val held = if (holdSound) audioSwapEngine else playerEngine
            held?.pause()
            delay(ms.toLong())
            held?.play()
            audioSwapAppliedMs += if (holdSound) ms else -ms
        }
    }
}

fun PlayerViewModel.setAudioSwapSyncVisible(visible: Boolean) {
    _audioSwap.value = _audioSwap.value?.copy(showSync = visible)
}

/** Back to the channel's own sound. */
fun PlayerViewModel.stopAudioSwap(resumeMain: Boolean = true) {
    val wasActive = _audioSwap.value != null || audioSwapEngine != null
    audioSwapJob?.cancel()
    audioSwapAdjustJob?.cancel()
    audioSwapJob = null
    audioSwapAdjustJob = null
    audioSwapEngine?.let { engine ->
        runCatching { engine.stop() }
        runCatching { engine.release() }
    }
    audioSwapEngine = null
    audioSwapAppliedMs = 0
    _audioSwap.value = null
    if (wasActive && resumeMain) {
        runCatching { playerEngine.play() }
        runCatching { playerEngine.setVolume(1f) }
    }
}
