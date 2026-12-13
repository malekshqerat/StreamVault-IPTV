package com.streamvault.app.ui.screens.player

import android.os.SystemClock
import androidx.lifecycle.viewModelScope
import com.streamvault.domain.model.ContentType
import com.streamvault.domain.model.Episode
import com.streamvault.player.timeshift.LiveTimeshiftStatus
import kotlinx.coroutines.launch

private const val PLAYBACK_CONTROL_MUTE_TOGGLE_DEBOUNCE_MS = 250L

fun PlayerViewModel.seekForward() {
    notifyUserActivity()
    playerEngine.seekForward(acceleratedSeekStep(direction = 1))
}

fun PlayerViewModel.seekBackward() {
    notifyUserActivity()
    playerEngine.seekBackward(acceleratedSeekStep(direction = -1))
}

/**
 * beOUT 1.8: presses close together in the same direction jump further (10 s, then 30 s, then 60 s),
 * and the burst is published for the glance bar.
 */
private fun PlayerViewModel.acceleratedSeekStep(direction: Int): Long {
    val now = android.os.SystemClock.elapsedRealtime()
    val sameBurst = SeekAccelerationLogic.continuesBurst(
        previousDirection = seekDirection,
        direction = direction,
        sinceLastMs = now - lastSeekAtMs
    )
    seekStreak = if (sameBurst) seekStreak + 1 else 0
    seekDirection = direction
    lastSeekAtMs = now
    val step = SeekAccelerationLogic.stepFor(seekStreak)
    val previousTotal = if (sameBurst) _seekGlance.value?.totalDeltaMs ?: 0L else 0L
    _seekGlance.value = SeekGlanceUiState(
        totalDeltaMs = previousTotal + direction * step,
        stepMs = step,
        atMs = now
    )
    seekGlanceJob?.cancel()
    seekGlanceJob = viewModelScope.launch {
        kotlinx.coroutines.delay(SeekAccelerationLogic.GLANCE_MS)
        _seekGlance.value = null
    }
    return step
}

fun PlayerViewModel.seekToLiveEdge() {
    notifyUserActivity()
    playerEngine.seekToLiveEdge()
}

fun PlayerViewModel.playEpisode(episode: Episode, showResumePrompt: Boolean = true) {
    prepare(
        streamUrl = episode.streamUrl,
        epgChannelId = null,
        internalChannelId = episode.id,
        categoryId = -1,
        providerId = episode.providerId,
        isVirtual = false,
        contentType = ContentType.SERIES_EPISODE.name,
        title = buildEpisodePlaybackTitle(episode),
        artworkUrl = episode.coverUrl ?: currentSeries.value?.posterUrl ?: currentSeries.value?.backdropUrl,
        seriesId = currentSeriesId ?: episode.seriesId.takeIf { it > 0L },
        seasonNumber = episode.seasonNumber,
        episodeNumber = episode.episodeNumber,
        showResumePrompt = showResumePrompt
    )
}

fun PlayerViewModel.toggleMute() {
    val now = SystemClock.elapsedRealtime()
    if (now - lastMuteToggleAtMs < PLAYBACK_CONTROL_MUTE_TOGGLE_DEBOUNCE_MS) return
    lastMuteToggleAtMs = now
    playerEngine.toggleMute()
    val muted = playerEngine.isMuted.value
    mutePersistJob?.cancel()
    mutePersistJob = viewModelScope.launch {
        preferencesRepository.setPlayerMuted(muted)
    }
}

fun PlayerViewModel.toggleControls() {
    closeChannelInfoOverlay()
    showControlsFlow.value = !showControlsFlow.value
    if (!showControlsFlow.value) {
        clearSeekPreview()
    }
}

fun PlayerViewModel.toggleAspectRatio() {
    val nextRatio = when (_aspectRatio.value) {
        AspectRatio.FIT -> AspectRatio.FILL
        AspectRatio.FILL -> AspectRatio.ZOOM
        AspectRatio.ZOOM -> AspectRatio.FIT
    }
    _aspectRatio.value = nextRatio

    if (currentContentId != -1L) {
        viewModelScope.launch {
            preferencesRepository.setAspectRatioForChannel(currentContentId, nextRatio.name)
        }
    }
}

fun PlayerViewModel.dismissResumePrompt(resume: Boolean) {
    val prompt = _resumePrompt.value
    _resumePrompt.value = ResumePromptState()
    if (resume && prompt.positionMs > 0) {
        playerEngine.seekTo(prompt.positionMs)
    }
    playerEngine.play()
}

fun PlayerViewModel.play() {
    notifyUserActivity()
    if (
        currentContentType == ContentType.LIVE &&
        timeshiftConfig.enabled &&
        timeshiftUiState.value.engineState.status == LiveTimeshiftStatus.PAUSED_BEHIND_LIVE
    ) {
        playerEngine.resumeTimeshift()
    } else {
        playerEngine.play()
    }
}

fun PlayerViewModel.pause() {
    notifyUserActivity()
    if (currentContentType == ContentType.LIVE && timeshiftConfig.enabled) {
        playerEngine.pauseTimeshift()
    } else {
        playerEngine.pause()
    }
}