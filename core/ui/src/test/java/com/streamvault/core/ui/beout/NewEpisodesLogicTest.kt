package com.streamvault.core.ui.beout

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewEpisodesLogicTest {
    @Test
    fun newOnlyAfterAnUpdateSinceLastVisit() {
        assertTrue(NewEpisodesLogic.isNew(lastModified = 200L, seenAt = 100L))
        assertFalse(NewEpisodesLogic.isNew(lastModified = 100L, seenAt = 100L))
        assertFalse(NewEpisodesLogic.isNew(lastModified = 200L, seenAt = null))
        assertFalse(NewEpisodesLogic.isNew(lastModified = 0L, seenAt = 100L))
    }
}
