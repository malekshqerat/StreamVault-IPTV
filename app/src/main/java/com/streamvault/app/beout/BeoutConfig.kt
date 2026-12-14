package com.streamvault.app.beout

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * beOUT Streams: settings that come from the beOUT website (later from its admin panel), so the app can be
 * changed without a new release. Read at every start; the last good copy is kept on the device, so the app
 * works offline and when the site is down. Unknown or missing values keep the built-in defaults.
 *
 * Sources, first answer wins:
 * 1. the panel's section "TV app" on the beOUT website (public setting "tvApp" in panel_settings),
 * 2. beout/app-config.json in this GitHub repository,
 * 3. the copy saved on the device, 4. the defaults below.
 *
 * The format is described in docs/BEOUT-APP-CONFIG.md.
 */
object BeoutConfig {
    /** The beOUT website's backend (Supabase on Lovable Cloud). */
    const val SITE = "https://c--16083894-581f-45d8-93ee-35979e76e216-prod.lovable.cloud"

    /** The site's public (publishable) key; the website's own pages send the same key. It is not a secret. */
    const val PUBLIC_KEY = "sb_publishable_O10oorQ_UXrSIk8I3oXkoA_LBdzdxrJ"

    private const val GITHUB = "https://raw.githubusercontent.com/malekshqerat/StreamVault-IPTV/master/beout/app-config.json"
    private const val PREFS = "beout_config"
    private const val KEY_JSON = "json"

    private val DEFAULT_SPORTS_CHANNELS = mapOf(
        "CL" to listOf("bein sports 1", "bein sports"),
        "PL" to listOf("bein sports 1", "bein sports 2", "bein sports"),
        "PD" to listOf("bein sports 3", "bein sports"),
        "SA" to listOf("bein sports 4", "bein sports"),
        "BL1" to listOf("sky sport", "bein sports"),
        "FL1" to listOf("bein sports"),
        "WC" to listOf("bein sports"),
        "EC" to listOf("bein sports")
    )

    /** Side rail buttons in their order. "settings" is always shown, so the app can never lock itself out. */
    val ALL_NAV = listOf("search", "home", "live", "movies", "series", "sports", "mylist", "guide", "settings")

    /** Hidden unless the panel turns them on: the guide opens from Live TV, so the rail stays short. */
    private val OFF_BY_DEFAULT = setOf("guide")

    var nav by mutableStateOf(ALL_NAV.filter { it !in OFF_BY_DEFAULT })
        private set
    var tmdbProxy by mutableStateOf("$SITE/functions/v1/panel-tmdb")
        private set
    /** A TMDB key sent by the panel (optional; the proxy keeps the key on the server). */
    var tmdbKey by mutableStateOf("")
        private set
    var sportsUrl by mutableStateOf("$SITE/functions/v1/football-matches")
        private set
    /** Competition code (CL, PL, PD, SA, BL1, FL1, ...) to channel names to look for in the subscription. */
    var sportsChannels by mutableStateOf<Map<String, List<String>>>(DEFAULT_SPORTS_CHANNELS)
        private set
    /** Logo links set in the panel for platform tiles (platform id to https link); the bundled logo is used otherwise. */
    var platformLogos by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var homeHidden by mutableStateOf<Set<String>>(emptySet())
        private set
    var heroSlides by mutableIntStateOf(8)
        private set
    var whatsapp by mutableStateOf("https://wa.me/970594257438")
        private set
    var website by mutableStateOf("https://beouts.com")
        private set
    var telegram by mutableStateOf("https://t.me/beout_streams")
        private set
    var notice by mutableStateOf<BeoutNotice?>(null)
        private set
    var minVersionCode by mutableIntStateOf(0)
        private set
    var pickForMe by mutableStateOf(true)
        private set
    var screensaver by mutableStateOf(true)
        private set
    var screensaverMinutes by mutableIntStateOf(5)
        private set
    var tmdbEnabled by mutableStateOf(true)
        private set
    var platformsEnabled by mutableStateOf(true)
        private set
    /** Defaults for a new install: "small" | "medium" | "large" and "auto" | "en" | "ar". */
    var defaultChannelSize by mutableStateOf("small")
        private set
    var defaultLanguage by mutableStateOf("auto")
        private set
    /** True once the start-up fetch has finished (with or without an answer). */
    var fetched by mutableStateOf(false)
        private set
    /** Goes up every time new settings arrive; screens can reload on it. */
    var revision by mutableIntStateOf(0)
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val http by lazy {
        OkHttpClient.Builder().connectTimeout(8, TimeUnit.SECONDS).readTimeout(10, TimeUnit.SECONDS).build()
    }
    @Volatile private var started = false

    fun init(context: Context) {
        if (started) return
        started = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getString(KEY_JSON, null)?.let { runCatching { applyJson(JSONObject(it)) } }
        scope.launch {
            // the panel's changes reach a running app too: read again every few minutes
            while (true) {
                val fresh = fetchPanel() ?: fetch(GITHUB, siteHeaders = false)
                // apply only real changes, so open screens do not reload every few minutes
                val text = fresh?.toString()
                if (fresh != null && text != prefs.getString(KEY_JSON, null) && runCatching { applyJson(fresh) }.isSuccess) {
                    prefs.edit().putString(KEY_JSON, text).apply()
                }
                fetchPanelNotices()?.let { panelNotices = it }
                fetched = true
                delay(REFRESH_MS)
            }
        }
    }

    private const val REFRESH_MS = 5 * 60_000L

    /** Notices from the panel's Notices section that are meant for the player and for everyone. */
    var panelNotices by mutableStateOf<List<BeoutNotice>>(emptyList())
        private set

    /** The panel's notices for the player (rpc panel_my_notices, the same one the website uses), newest first. */
    private fun fetchPanelNotices(): List<BeoutNotice>? = runCatching {
        val body = "{\"p_where\":\"player\"}".toRequestBody("application/json".toMediaType())
        val req = siteHeaders(Request.Builder().url("$SITE/rest/v1/rpc/panel_my_notices"))
            .header("Accept", "application/json")
            .post(body)
            .build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) return@use null
            val arr = org.json.JSONArray(r.body?.string().orEmpty())
            val ar = java.util.Locale.getDefault().language == "ar"
            (0 until arr.length()).mapNotNull { i ->
                val n = arr.optJSONObject(i) ?: return@mapNotNull null
                fun pick(a: String, e: String): String {
                    val first = n.optString(if (ar) a else e).takeUnless { it == "null" }.orEmpty()
                    val second = n.optString(if (ar) e else a).takeUnless { it == "null" }.orEmpty()
                    return first.ifBlank { second }
                }
                val text = pick("body_ar", "body_en")
                val title = pick("title_ar", "title_en")
                if (text.isBlank() && title.isBlank()) null
                else BeoutNotice(id = "panel:" + n.optString("id"), title = title, text = text)
            }
        }
    }.getOrNull()

    /** Headers the site's functions expect (the public key only). */
    fun siteHeaders(builder: Request.Builder): Request.Builder =
        builder.header("apikey", PUBLIC_KEY).header("Authorization", "Bearer $PUBLIC_KEY")

    /** The panel's "tvApp" row, readable by anyone (the website reads public settings the same way). */
    private fun fetchPanel(): JSONObject? = runCatching {
        val req = siteHeaders(Request.Builder().url("$SITE/rest/v1/panel_settings?key=eq.tvApp&select=value"))
            .header("Accept", "application/json")
            .build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) return@use null
            val arr = org.json.JSONArray(r.body?.string().orEmpty())
            arr.optJSONObject(0)?.optJSONObject("value")?.takeIf { it.length() > 0 }
        }
    }.getOrNull()

    private fun fetch(url: String, siteHeaders: Boolean): JSONObject? = runCatching {
        val req = Request.Builder().url(url).header("Accept", "application/json").let { if (siteHeaders) siteHeaders(it) else it }.build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) return@use null
            val o = JSONObject(r.body?.string().orEmpty())
            // the site may wrap it as {"config": {...}}
            o.optJSONObject("config") ?: o.takeIf { it.has("version") }
        }
    }.getOrNull()

    /** Reads every known value; anything missing keeps its current value. */
    private fun applyJson(o: JSONObject) {
        o.optJSONObject("nav")?.let { n ->
            val order = n.optJSONArray("order")?.let { a -> (0 until a.length()).map { a.optString(it) } }?.filter { it in ALL_NAV }
            val base = (order ?: ALL_NAV) + ALL_NAV.filter { order != null && it !in order }
            nav = base.distinct().filter { id -> id == "settings" || n.optBoolean(id, id !in OFF_BY_DEFAULT) }
        }
        o.optJSONObject("tmdb")?.let { t ->
            t.optString("proxy").takeIf { it.startsWith("https://") }?.let { tmdbProxy = it }
            tmdbKey = t.optString("key").trim()
        }
        o.optJSONObject("sports")?.let { sp ->
            sp.optString("url").takeIf { it.startsWith("https://") }?.let { sportsUrl = it }
            sp.optJSONObject("channels")?.let { c ->
                sportsChannels = c.keys().asSequence().associateWith { k ->
                    c.optJSONArray(k)?.let { a -> (0 until a.length()).map { a.optString(it) }.filter { it.isNotBlank() } }.orEmpty()
                }
            }
        }
        o.optJSONObject("home")?.let { h ->
            homeHidden = h.optJSONArray("hidden")?.let { a -> (0 until a.length()).map { a.optString(it) }.toSet() } ?: homeHidden
            heroSlides = h.optInt("heroSlides", heroSlides).coerceIn(1, 12)
        }
        o.optJSONObject("platformLogos")?.let { l ->
            platformLogos = l.keys().asSequence()
                .associateWith { k -> l.optString(k).trim() }
                .filterValues { it.startsWith("https://") }
        }
        o.optJSONObject("contact")?.let { c ->
            c.optString("whatsapp").takeIf { it.startsWith("https://") }?.let { whatsapp = it }
            c.optString("website").takeIf { it.startsWith("https://") }?.let { website = it }
            c.optString("telegram").takeIf { it.startsWith("https://") }?.let { telegram = it }
        }
        o.optJSONObject("features")?.let { f ->
            pickForMe = f.optBoolean("pickForMe", pickForMe)
            screensaver = f.optBoolean("screensaver", screensaver)
            screensaverMinutes = f.optInt("screensaverMinutes", screensaverMinutes).coerceIn(1, 60)
            tmdbEnabled = f.optBoolean("tmdb", tmdbEnabled)
            platformsEnabled = f.optBoolean("platforms", platformsEnabled)
            if (!f.optBoolean("sports", true)) nav = nav.filter { it != "sports" }
        }
        o.optJSONObject("defaults")?.let { d ->
            d.optString("channelSize").takeIf { it in setOf("small", "medium", "large") }?.let { defaultChannelSize = it }
            d.optString("language").takeIf { it in setOf("auto", "en", "ar") }?.let { defaultLanguage = it }
        }
        notice = o.optJSONObject("notice")?.takeIf { it.optBoolean("enabled", false) }?.let {
            BeoutNotice(id = it.optString("id"), title = it.optString("title"), text = it.optString("text"))
        }
        minVersionCode = o.optJSONObject("update")?.optInt("minVersionCode", 0) ?: 0
        revision += 1
    }

    fun isVisible(navId: String): Boolean = navId in nav
}

/** A message from the panel shown once inside the app. */
data class BeoutNotice(val id: String, val title: String, val text: String)
