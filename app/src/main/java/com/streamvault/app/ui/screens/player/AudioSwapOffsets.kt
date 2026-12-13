package com.streamvault.app.ui.screens.player

import android.content.Context

/** beOUT 1.10: the sound timing chosen for each pair of channels (picture channel + sound channel). */
object AudioSwapOffsets {
    private const val PREFS = "beout_audio_swap"
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private fun key(videoId: Long, audioId: Long) = "${videoId}_$audioId"

    fun get(videoId: Long, audioId: Long): Int =
        appContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)?.getInt(key(videoId, audioId), 0) ?: 0

    fun save(videoId: Long, audioId: Long, offsetMs: Int) {
        appContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)?.edit()?.putInt(key(videoId, audioId), offsetMs)?.apply()
    }
}
