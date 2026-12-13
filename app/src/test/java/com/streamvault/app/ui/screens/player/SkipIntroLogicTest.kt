package com.streamvault.app.ui.screens.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkipIntroLogicTest {
    @Test
    fun offeredOnlyEarlyInEpisodesAndOnce() {
        assertTrue(SkipIntroLogic.isOffered("SERIES_EPISODE", 60_000L, alreadySkipped = false))
        assertFalse(SkipIntroLogic.isOffered("SERIES_EPISODE", 60_000L, alreadySkipped = true))
        assertFalse(SkipIntroLogic.isOffered("MOVIE", 60_000L, alreadySkipped = false))
        assertFalse(SkipIntroLogic.isOffered("SERIES_EPISODE", 2_000L, alreadySkipped = false))
        assertFalse(SkipIntroLogic.isOffered("SERIES_EPISODE", 600_000L, alreadySkipped = false))
    }
}
