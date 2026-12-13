package com.streamvault.app.ui.screens.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeekAccelerationLogicTest {
    @Test
    fun stepGrowsWithTheStreak() {
        assertEquals(10_000L, SeekAccelerationLogic.stepFor(0))
        assertEquals(10_000L, SeekAccelerationLogic.stepFor(2))
        assertEquals(30_000L, SeekAccelerationLogic.stepFor(3))
        assertEquals(60_000L, SeekAccelerationLogic.stepFor(6))
    }

    @Test
    fun burstNeedsSameDirectionAndShortGap() {
        assertTrue(SeekAccelerationLogic.continuesBurst(1, 1, 400))
        assertFalse(SeekAccelerationLogic.continuesBurst(1, -1, 400))
        assertFalse(SeekAccelerationLogic.continuesBurst(1, 1, 5_000))
    }
}
