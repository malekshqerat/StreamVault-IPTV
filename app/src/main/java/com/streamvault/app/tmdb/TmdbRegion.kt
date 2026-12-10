package com.streamvault.app.tmdb

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * beOUT Streams: the viewer's country for "Top 10 in your country", found the same way as the beouts.com web player:
 * get.geojs.io, then ipapi.co, then the device's own region. Remembered for a week.
 */
object TmdbRegion {
    private const val PREFS = "beout_tmdb"
    private const val KEY_CODE = "detected_region"
    private const val KEY_AT = "detected_region_at"
    private const val WEEK_MS = 7L * 24 * 60 * 60 * 1000

    private fun valid(code: String?): Boolean = code != null && Regex("^[A-Z]{2}$").matches(code)

    private fun get(url: String): String? = runCatching {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 5000
        c.readTimeout = 5000
        try {
            if (c.responseCode in 200..299) c.inputStream.bufferedReader().use { it.readText() } else null
        } finally {
            c.disconnect()
        }
    }.getOrNull()

    /** The chosen country (Settings), else the detected one. */
    suspend fun current(context: Context): String {
        val chosen = TmdbSettings.region.uppercase(Locale.US)
        if (TmdbSettings.region != TmdbSettings.AUTO && valid(chosen)) return chosen
        return detect(context)
    }

    suspend fun detect(context: Context): String = withContext(Dispatchers.IO) {
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = p.getString(KEY_CODE, null)
        if (valid(saved) && System.currentTimeMillis() - p.getLong(KEY_AT, 0L) < WEEK_MS) return@withContext saved!!
        val code = get("https://get.geojs.io/v1/ip/country.json")
            ?.let { runCatching { JSONObject(it).optString("country") }.getOrNull() }
            ?.uppercase(Locale.US)?.takeIf(::valid)
            ?: get("https://ipapi.co/country/")?.trim()?.uppercase(Locale.US)?.takeIf(::valid)
            ?: Locale.getDefault().country.uppercase(Locale.US).takeIf(::valid)
            ?: "US"
        p.edit().putString(KEY_CODE, code).putLong(KEY_AT, System.currentTimeMillis()).apply()
        code
    }

    /** Countries TMDB knows well, used when the viewer's own country has too few titles. */
    fun chain(code: String): List<String> = listOf(code, "SA", "AE", "US").distinct()

    /** Countries offered in Settings (ISO codes, shown with the device's country names). */
    val CHOICES = listOf(
        "SA", "AE", "EG", "IL", "PS", "JO", "KW", "QA", "BH", "OM", "IQ", "LB", "MA", "DZ", "TN",
        "TR", "US", "GB", "DE", "FR", "NL", "SE", "ES", "IT", "CA", "AU"
    )

    fun countryName(code: String): String = Locale("", code).getDisplayCountry(Locale.getDefault()).ifBlank { code }
}
