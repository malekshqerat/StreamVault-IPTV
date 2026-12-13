package com.streamvault.core.ui.beout

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf

/**
 * beOUT 1.9: "new episode" marks. When a series page is opened, the series' provider update time is kept;
 * if the provider later updates the series (a new episode), the series shows "New" until it is opened again.
 * Only series the viewer has opened before are marked.
 */
object NewEpisodes {
    private const val PREFS = "beout_series_seen"
    private val seen = mutableStateMapOf<Long, Long>()
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.all.forEach { (key, value) ->
            val id = key.toLongOrNull() ?: return@forEach
            (value as? Long)?.let { seen[id] = it }
        }
    }

    /** True when the provider updated the series after the viewer last opened it. */
    fun isNew(seriesId: Long, lastModified: Long): Boolean =
        NewEpisodesLogic.isNew(lastModified, seen[seriesId])

    /** Series the viewer has opened (newest first is not tracked; at most [limit]). */
    fun seenIds(limit: Int = 300): List<Long> = seen.keys.take(limit)

    fun markSeen(seriesId: Long, lastModified: Long) {
        if (lastModified <= 0L) return
        if ((seen[seriesId] ?: -1L) >= lastModified) return
        seen[seriesId] = lastModified
        appContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)?.edit()?.putLong(seriesId.toString(), lastModified)?.apply()
    }
}

/** Plain rule, tested on the JVM. */
object NewEpisodesLogic {
    fun isNew(lastModified: Long, seenAt: Long?): Boolean =
        seenAt != null && lastModified > 0L && lastModified > seenAt
}
