package com.streamvault.app.ui.screens.player

/**
 * beOUT 1.8: when the "Skip intro" chip is offered. IPTV providers do not send intro times, so it is a fixed
 * jump offered in the first minutes of an episode, once per episode.
 */
object SkipIntroLogic {
    const val JUMP_MS = 85_000L
    private const val FROM_MS = 10_000L
    private const val UNTIL_MS = 300_000L

    fun isOffered(contentType: String, positionMs: Long, alreadySkipped: Boolean): Boolean =
        contentType == "SERIES_EPISODE" && !alreadySkipped && positionMs in FROM_MS..UNTIL_MS
}
