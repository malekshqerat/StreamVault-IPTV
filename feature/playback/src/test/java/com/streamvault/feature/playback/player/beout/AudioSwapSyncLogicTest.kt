package com.streamvault.feature.playback.player.beout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AudioSwapSyncLogicTest {
    @Test
    fun laterSoundHoldsTheSound() {
        assertEquals(true to 2_400, AudioSwapSyncLogic.nextHold(appliedMs = 0, targetMs = 2_400))
    }

    @Test
    fun earlierSoundHoldsThePicture() {
        assertEquals(false to 500, AudioSwapSyncLogic.nextHold(appliedMs = 2_000, targetMs = 1_500))
    }

    @Test
    fun inStepNeedsNothing() {
        assertNull(AudioSwapSyncLogic.nextHold(appliedMs = 700, targetMs = 700))
    }

    @Test
    fun timingIsLimited() {
        assertEquals(15_000, AudioSwapSyncLogic.clamp(40_000))
        assertEquals(-15_000, AudioSwapSyncLogic.clamp(-40_000))
    }
}
