package com.streamvault.feature.playback.player.beout

import com.streamvault.domain.model.ContentType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkipIntroLogicTest {
    @Test
    fun offeredInTheFirstMinutesOfAnEpisode() {
        assertTrue(SkipIntroLogic.isOffered(ContentType.SERIES_EPISODE, 30_000L, alreadySkipped = false))
    }

    @Test
    fun notOfferedTooEarlyTooLateOrTwice() {
        assertFalse(SkipIntroLogic.isOffered(ContentType.SERIES_EPISODE, 5_000L, alreadySkipped = false))
        assertFalse(SkipIntroLogic.isOffered(ContentType.SERIES_EPISODE, 400_000L, alreadySkipped = false))
        assertFalse(SkipIntroLogic.isOffered(ContentType.SERIES_EPISODE, 30_000L, alreadySkipped = true))
    }

    @Test
    fun notOfferedForFilmsOrLive() {
        assertFalse(SkipIntroLogic.isOffered(ContentType.MOVIE, 30_000L, alreadySkipped = false))
        assertFalse(SkipIntroLogic.isOffered(ContentType.LIVE, 30_000L, alreadySkipped = false))
    }
}
