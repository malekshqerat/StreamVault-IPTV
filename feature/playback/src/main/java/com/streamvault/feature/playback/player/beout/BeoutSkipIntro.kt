package com.streamvault.feature.playback.player.beout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streamvault.domain.model.ContentType
import com.streamvault.feature.playback.player.PlayerViewModel
import com.streamvault.feature.playback.player.SkippableChapterType
import com.streamvault.feature.playback.player.overlay.SkipChapterOverlay
import com.streamvault.feature.playback.player.seekTo

/**
 * beOUT: when the "Skip intro" button is offered. IPTV providers send no intro times, so it is a fixed
 * jump offered in the first minutes of an episode, once per episode.
 */
object SkipIntroLogic {
    const val JUMP_MS = 85_000L
    private const val FROM_MS = 10_000L
    private const val UNTIL_MS = 300_000L

    fun isOffered(contentType: ContentType, positionMs: Long, alreadySkipped: Boolean): Boolean =
        contentType == ContentType.SERIES_EPISODE && !alreadySkipped && positionMs in FROM_MS..UNTIL_MS
}

/** Shown only when the episode has no intro chapter of its own (that one uses upstream's chapter skip). */
@Composable
internal fun BeoutSkipIntroHost(viewModel: PlayerViewModel) {
    val position by viewModel.playerEngine.currentPosition.collectAsStateWithLifecycle()
    val episodeId = viewModel.currentContentId
    var skippedFor by rememberSaveable { mutableStateOf(-1L) }
    if (!SkipIntroLogic.isOffered(viewModel.currentContentType, position, alreadySkipped = skippedFor == episodeId)) return
    Box(Modifier.fillMaxSize()) {
        SkipChapterOverlay(
            chapterType = SkippableChapterType.INTRO,
            onSkip = {
                skippedFor = episodeId
                viewModel.seekTo(position + SkipIntroLogic.JUMP_MS)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 32.dp, bottom = 32.dp)
        )
    }
}
