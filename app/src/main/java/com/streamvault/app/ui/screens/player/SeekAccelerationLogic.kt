package com.streamvault.app.ui.screens.player

/** beOUT 1.8: the step rule for remote seeking. Plain Kotlin so it can be tested on the JVM. */
object SeekAccelerationLogic {
    /** Presses closer than this, in the same direction, count as one burst. */
    const val BURST_GAP_MS = 1_200L

    /** How long the glance bar stays after the last press. */
    const val GLANCE_MS = 2_500L

    fun continuesBurst(previousDirection: Int, direction: Int, sinceLastMs: Long): Boolean =
        previousDirection == direction && sinceLastMs in 0..BURST_GAP_MS

    /** 1st–3rd press: 10 s, 4th–6th: 30 s, then 60 s. */
    fun stepFor(streak: Int): Long = when {
        streak < 3 -> 10_000L
        streak < 6 -> 30_000L
        else -> 60_000L
    }
}
