package com.streamvault.app.tmdb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/** A movie or series on TMDB. [type] is "movie" or "tv". Picture fields hold full addresses. */
data class TmdbTitle(
    val id: Int,
    val type: String,
    val title: String,
    val originalTitle: String,
    val year: Int?,
    val overview: String,
    val poster: String?,
    val backdrop: String?,
    val vote: Double,
    val genreIds: List<Int>
)

data class TmdbCast(val id: Int, val name: String, val role: String, val photo: String?)

/** Pictures of one title for big headings: the wide backdrop and the title's own logo (transparent PNG). */
data class TmdbArt(val id: Int, val backdrop: String?, val logo: String?)

data class TmdbDetails(
    val title: TmdbTitle,
    val genres: List<String>,
    val runtimeMinutes: Int?,
    val seasons: Int?,
    val tagline: String,
    val cast: List<TmdbCast>,
    /** YouTube key of the trailer, or null. */
    val trailerKey: String?,
    val similar: List<TmdbTitle>,
    val certification: String?
)

data class TmdbPerson(
    val id: Int,
    val name: String,
    val biography: String,
    val photo: String?,
    val birthday: String?,
    val place: String?,
    val works: List<TmdbTitle>
)

/**
 * beOUT Streams: TMDB client (api.themoviedb.org/3), the same lists the beouts.com web player uses.
 * Works with a v3 API key and with a v4 read token. Answers are kept in memory for 6 hours.
 */
object TmdbClient {
    private const val API = "https://api.themoviedb.org/3"
    private const val IMG = "https://image.tmdb.org/t/p/"
    private const val TTL_MS = 6L * 60 * 60 * 1000

    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }
    private val cache = ConcurrentHashMap<String, Pair<Long, Any>>()

    fun clearCache() = cache.clear()

    /** TMDB language of the app's language: Arabic gives "ar-SA", every other language "en-US". */
    fun language(): String = if (Locale.getDefault().language == "ar") "ar-SA" else "en-US"

    fun image(path: String?, size: String): String? =
        path?.takeIf { it.startsWith("/") }?.let { IMG + size + it }

    /** The key in use: the one typed in Settings, else one sent by the beOUT panel; blank means "use the site's proxy". */
    private fun activeKey(): String = TmdbSettings.apiKey.ifBlank { com.streamvault.app.beout.BeoutConfig.tmdbKey }

    /**
     * Raw GET; null on any error. With a key the app calls TMDB itself; without one it asks the beOUT website,
     * which answers with the owner's key (set in the site's admin panel), so TMDB works with nothing to type.
     */
    private fun get(path: String, query: Map<String, String>, key: String = activeKey()): JSONObject? {
        // the beOUT panel can switch TMDB off for every app (a key being tested in Settings still works)
        if (!com.streamvault.app.beout.BeoutConfig.tmdbEnabled && path != "/configuration") return null
        if (key.isBlank()) return viaSite(path, query)
        return runCatching {
            val url = (API + path).toHttpUrl().newBuilder().apply {
                query.forEach { (k, v) -> addQueryParameter(k, v) }
                // a v4 read token is a JWT ("eyJ..."); a v3 key goes into the query
                if (!key.startsWith("eyJ")) addQueryParameter("api_key", key)
            }.build()
            val req = Request.Builder().url(url).header("Accept", "application/json").apply {
                if (key.startsWith("eyJ")) header("Authorization", "Bearer $key")
            }.build()
            http.newCall(req).execute().use { r -> if (r.isSuccessful) r.body?.string()?.let(::JSONObject) else null }
        }.getOrNull()
    }

    @Volatile private var siteDownUntil = 0L

    /** TMDB through the beOUT website (function panel-tmdb). Paused for 10 minutes after the site says it has no key. */
    private fun viaSite(path: String, query: Map<String, String>): JSONObject? {
        val proxy = com.streamvault.app.beout.BeoutConfig.tmdbProxy
        if (proxy.isBlank() || System.currentTimeMillis() < siteDownUntil) return null
        return runCatching {
            val body = JSONObject().put("path", path).put("query", JSONObject(query)).toString()
            val req = com.streamvault.app.beout.BeoutConfig.siteHeaders(Request.Builder().url(proxy))
                .header("Accept", "application/json")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()
            http.newCall(req).execute().use { r ->
                if (r.code == 503 || r.code == 401 || r.code == 403) siteDownUntil = System.currentTimeMillis() + 10 * 60_000L
                if (r.isSuccessful) r.body?.string()?.let(::JSONObject) else null
            }
        }.getOrNull()
    }

    /** Whether TMDB can be used now (own key, panel key, or the site's proxy). */
    fun available(): Boolean = com.streamvault.app.beout.BeoutConfig.tmdbEnabled &&
        (activeKey().isNotBlank() || com.streamvault.app.beout.BeoutConfig.tmdbProxy.isNotBlank())

    @Suppress("UNCHECKED_CAST")
    private suspend fun <T : Any> cached(name: String, load: () -> T?): T? = withContext(Dispatchers.IO) {
        val hit = cache[name]
        if (hit != null && System.currentTimeMillis() - hit.first < TTL_MS) return@withContext hit.second as T
        val v = load()
        if (v != null) cache[name] = System.currentTimeMillis() to v
        v
    }

    /** Whether the key works (checked against /configuration). */
    suspend fun testKey(key: String): Boolean = withContext(Dispatchers.IO) {
        key.isNotBlank() && get("/configuration", emptyMap(), key.trim()) != null
    }

    private fun yearOf(date: String?): Int? = date?.take(4)?.toIntOrNull()

    private fun title(o: JSONObject, fallbackType: String): TmdbTitle? {
        val type = o.optString("media_type").takeIf { it == "movie" || it == "tv" } ?: fallbackType
        if (type != "movie" && type != "tv") return null
        val id = o.optInt("id", 0).takeIf { it > 0 } ?: return null
        val name = (if (type == "movie") o.optString("title") else o.optString("name")).ifBlank { return null }
        val original = if (type == "movie") o.optString("original_title") else o.optString("original_name")
        val date = if (type == "movie") o.optString("release_date") else o.optString("first_air_date")
        val genres = o.optJSONArray("genre_ids")?.let { a -> (0 until a.length()).map { a.optInt(it) } }.orEmpty()
        return TmdbTitle(
            id = id, type = type, title = name, originalTitle = original.ifBlank { name }, year = yearOf(date),
            overview = o.optString("overview"),
            poster = image(o.optString("poster_path").takeIf { it.isNotBlank() && it != "null" }, "w342"),
            backdrop = image(o.optString("backdrop_path").takeIf { it.isNotBlank() && it != "null" }, "w1280"),
            vote = o.optDouble("vote_average", 0.0).let { if (it.isNaN()) 0.0 else it },
            genreIds = genres
        )
    }

    private fun titles(a: JSONArray?, fallbackType: String): List<TmdbTitle> =
        if (a == null) emptyList() else (0 until a.length()).mapNotNull { i -> a.optJSONObject(i)?.let { title(it, fallbackType) } }

    /**
     * A TMDB list by the web player's section names: "trending_day", "trending_movie_day", "trending_tv_day",
     * "popular_movies", "popular_tv", "top_rated_movies", "top_rated_tv", "now_playing", "upcoming",
     * "region_movies:SA", "region_tv:SA", "genre_movie:28", "genre_tv:18".
     */
    suspend fun chart(section: String, pages: Int = 1): List<TmdbTitle> = cached("chart:$section:$pages:${language()}") {
        val name = section.substringBefore(":")
        val arg = section.substringAfter(":", "")
        val streaming = mapOf("with_watch_monetization_types" to "flatrate|free|ads", "sort_by" to "popularity.desc", "vote_count.gte" to "20")
        val (path, type, extra) = when (name) {
            "trending_day" -> Triple("/trending/all/day", "mixed", emptyMap())
            "trending_week" -> Triple("/trending/all/week", "mixed", emptyMap())
            "trending_movie_day" -> Triple("/trending/movie/day", "movie", emptyMap())
            "trending_tv_day" -> Triple("/trending/tv/day", "tv", emptyMap())
            "popular_movies" -> Triple("/movie/popular", "movie", emptyMap())
            "popular_tv" -> Triple("/tv/popular", "tv", emptyMap())
            "top_rated_movies" -> Triple("/movie/top_rated", "movie", emptyMap())
            "top_rated_tv" -> Triple("/tv/top_rated", "tv", emptyMap())
            "now_playing" -> Triple("/movie/now_playing", "movie", emptyMap())
            "upcoming" -> Triple("/movie/upcoming", "movie", emptyMap())
            "region_movies" -> Triple("/discover/movie", "movie", streaming + mapOf("watch_region" to arg, "region" to arg))
            "region_tv" -> Triple("/discover/tv", "tv", streaming + mapOf("watch_region" to arg))
            "genre_movie" -> Triple("/discover/movie", "movie", mapOf("with_genres" to arg, "sort_by" to "popularity.desc", "vote_count.gte" to "200"))
            "genre_tv" -> Triple("/discover/tv", "tv", mapOf("with_genres" to arg, "sort_by" to "popularity.desc", "vote_count.gte" to "100"))
            else -> return@cached null
        }
        val out = ArrayList<TmdbTitle>()
        for (page in 1..pages.coerceIn(1, 3)) {
            val o = get(path, extra + mapOf("language" to language(), "page" to page.toString())) ?: break
            out += titles(o.optJSONArray("results"), if (type == "mixed") "" else type)
        }
        out.distinctBy { it.type + it.id }.takeIf { it.isNotEmpty() }
    }.orEmpty()

    /** Search one type ("movie" or "tv"); the year narrows the search when known. */
    suspend fun search(type: String, query: String, year: Int?): List<TmdbTitle> = cached("search:$type:$query:$year:${language()}") {
        if (query.isBlank()) return@cached null
        val q = mutableMapOf("query" to query, "language" to language(), "include_adult" to "false")
        if (year != null) q[if (type == "movie") "year" else "first_air_date_year"] = year.toString()
        get("/search/$type", q)?.let { titles(it.optJSONArray("results"), type) }
    }.orEmpty()

    suspend fun details(type: String, id: Int): TmdbDetails? = cached("details:$type:$id:${language()}") {
        val o = get("/$type/$id", mapOf("language" to language(), "append_to_response" to "credits,videos,similar,release_dates,content_ratings", "include_video_language" to "${language().take(2)},en,null"))
            ?: return@cached null
        val t = title(o, type) ?: return@cached null
        val cast = o.optJSONObject("credits")?.optJSONArray("cast")?.let { a ->
            (0 until minOf(a.length(), 20)).mapNotNull { i ->
                val c = a.optJSONObject(i) ?: return@mapNotNull null
                val pid = c.optInt("id", 0).takeIf { it > 0 } ?: return@mapNotNull null
                TmdbCast(pid, c.optString("name"), c.optString("character"), image(c.optString("profile_path").takeIf { it.isNotBlank() && it != "null" }, "w185"))
            }
        }.orEmpty()
        val videos = o.optJSONObject("videos")?.optJSONArray("results")
        val trailer = videos?.let { a ->
            val list = (0 until a.length()).mapNotNull { a.optJSONObject(it) }.filter { it.optString("site") == "YouTube" }
            (list.firstOrNull { it.optString("type") == "Trailer" && it.optBoolean("official") }
                ?: list.firstOrNull { it.optString("type") == "Trailer" }
                ?: list.firstOrNull { it.optString("type") == "Teaser" })?.optString("key")
        }
        val genres = o.optJSONArray("genres")?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it)?.optString("name") } }.orEmpty()
        val runtime = if (type == "movie") o.optInt("runtime", 0).takeIf { it > 0 }
        else o.optJSONArray("episode_run_time")?.optInt(0, 0)?.takeIf { it > 0 }
        TmdbDetails(
            title = t,
            genres = genres,
            runtimeMinutes = runtime,
            seasons = if (type == "tv") o.optInt("number_of_seasons", 0).takeIf { it > 0 } else null,
            tagline = o.optString("tagline"),
            cast = cast,
            trailerKey = trailer?.takeIf { it.isNotBlank() },
            similar = titles(o.optJSONObject("similar")?.optJSONArray("results"), type).take(20),
            certification = null
        )
    }

    suspend fun person(id: Int): TmdbPerson? = cached("person:$id:${language()}") {
        val o = get("/person/$id", mapOf("language" to language(), "append_to_response" to "combined_credits")) ?: return@cached null
        val works = titles(o.optJSONObject("combined_credits")?.optJSONArray("cast"), "")
            .distinctBy { it.type + it.id }
            .sortedByDescending { it.year ?: 0 }
        TmdbPerson(
            id = id,
            name = o.optString("name"),
            biography = o.optString("biography"),
            photo = image(o.optString("profile_path").takeIf { it.isNotBlank() && it != "null" }, "w500"),
            birthday = o.optString("birthday").takeIf { it.isNotBlank() && it != "null" },
            place = o.optString("place_of_birth").takeIf { it.isNotBlank() && it != "null" },
            works = works
        )
    }

    /** The title's logo in the app language, else English, else any language; PNG only (SVG cannot be drawn). */
    suspend fun logo(type: String, id: Int): String? = cached("logo:$type:$id:${language()}") {
        val lang = language().take(2)
        val o = get("/$type/$id/images", mapOf("include_image_language" to "$lang,en,null")) ?: return@cached null
        val a = o.optJSONArray("logos") ?: return@cached ""
        val list = (0 until a.length()).mapNotNull { a.optJSONObject(it) }
            .filter { it.optString("file_path").endsWith(".png", ignoreCase = true) }
        val pick = list.firstOrNull { it.optString("iso_639_1") == lang }
            ?: list.firstOrNull { it.optString("iso_639_1") == "en" }
            ?: list.firstOrNull()
        image(pick?.optString("file_path"), "w500") ?: ""
    }?.ifBlank { null }

    /**
     * Backdrop and logo of a library title. Uses the provider's TMDB id when it has one,
     * otherwise searches TMDB by the cleaned name and year. Null without a key or when nothing is found.
     */
    suspend fun art(type: String, name: String, year: Int?, tmdbId: Long?): TmdbArt? {
        if (!available()) return null
        val id = tmdbId?.toInt()?.takeIf { it > 0 }
            ?: search(type, TitleText.searchTitle(name), year ?: TitleText.yearOf(name)).firstOrNull()?.id
            ?: return null
        val backdrop = details(type, id)?.title?.backdrop
        return TmdbArt(id = id, backdrop = backdrop, logo = logo(type, id))
    }
}
