package com.streamvault.app.tmdb

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * beOUT Streams: TMDB settings of this device. Without a key typed in Settings > TMDB the app uses the beOUT website.
 * Region "auto" means: the country detected from the internet connection (see [TmdbRegion]).
 */
object TmdbSettings {
    private const val PREFS = "beout_tmdb"
    private const val KEY_API = "api_key"
    private const val KEY_REGION = "region"

    var apiKey by mutableStateOf("")
        private set
    var region by mutableStateOf(AUTO)
        private set

    const val AUTO = "auto"

    @Volatile private var loaded = false

    fun init(context: Context) {
        if (loaded) return
        loaded = true
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        apiKey = p.getString(KEY_API, "").orEmpty()
        region = p.getString(KEY_REGION, AUTO).orEmpty().ifBlank { AUTO }
        // beOUT 2.0: the key and country are edited in feature/settings (BeoutTmdbSettingsBlock); follow its changes
        p.registerOnSharedPreferenceChangeListener(listener)
    }

    private val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { prefs, changed ->
        when (changed) {
            KEY_API -> {
                apiKey = prefs.getString(KEY_API, "").orEmpty()
                TmdbClient.clearCache()
            }
            KEY_REGION -> {
                region = prefs.getString(KEY_REGION, AUTO).orEmpty().ifBlank { AUTO }
                TmdbClient.clearCache()
            }
        }
    }

    /** TMDB is usable: own key, a key from the beOUT panel, or the beOUT website's proxy. */
    val hasKey: Boolean get() = TmdbClient.available()

    fun saveApiKey(context: Context, key: String) {
        apiKey = key.trim()
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_API, apiKey).apply()
        TmdbClient.clearCache()
    }

    fun saveRegion(context: Context, code: String) {
        region = code.ifBlank { AUTO }
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_REGION, region).apply()
        TmdbClient.clearCache()
    }
}
