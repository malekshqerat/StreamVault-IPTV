package com.streamvault.feature.playback.player

import org.junit.Assert.assertEquals
import org.junit.Test

class SeekAccelerationTest {
    @Test
    fun stepGrowsWithTheStreak() {
        assertEquals(10_000L, SeekAccelerationLogic.stepFor(0))
        assertEquals(10_000L, SeekAccelerationLogic.stepFor(2))
        assertEquals(30_000L, SeekAccelerationLogic.stepFor(3))
        assertEquals(60_000L, SeekAccelerationLogic.stepFor(6))
    }

    @Test
    fun presses_in_a_row_grow_the_step_and_a_pause_resets_it() {
        val tracker = SeekTargetTracker(accelerate = true)
        val steps = (0 until 7).map { i ->
            tracker.next(SeekDirection.FORWARD, enginePositionMs = 0L, durationMs = 3_600_000L, nowMs = i * 300L)!!.appliedDeltaMs
        }
        assertEquals(listOf(10_000L, 10_000L, 10_000L, 30_000L, 30_000L, 30_000L, 60_000L), steps)
        val afterPause = tracker.next(SeekDirection.FORWARD, enginePositionMs = 0L, durationMs = 3_600_000L, nowMs = 60_000L)!!
        assertEquals(10_000L, afterPause.appliedDeltaMs)
    }

    @Test
    fun changing_direction_resets_the_step() {
        val tracker = SeekTargetTracker(accelerate = true)
        repeat(4) { i -> tracker.next(SeekDirection.FORWARD, 600_000L, 3_600_000L, i * 300L) }
        val back = tracker.next(SeekDirection.BACKWARD, 600_000L, 3_600_000L, 1_300L)!!
        assertEquals(10_000L, back.appliedDeltaMs)
    }

    @Test
    fun without_acceleration_the_step_stays_ten_seconds() {
        val tracker = SeekTargetTracker()
        val steps = (0 until 5).map { i -> tracker.next(SeekDirection.FORWARD, 0L, 3_600_000L, i * 300L)!!.appliedDeltaMs }
        assertEquals(List(5) { 10_000L }, steps)
    }
}
