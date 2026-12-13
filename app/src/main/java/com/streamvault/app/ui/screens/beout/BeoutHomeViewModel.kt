package com.streamvault.app.ui.screens.beout

import android.content.Context
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.app.tmdb.PlatformCatalog
import com.streamvault.app.tmdb.StreamPlatform
import com.streamvault.app.tmdb.TitleText
import com.streamvault.app.tmdb.TmdbClient
import com.streamvault.app.tmdb.TmdbRegion
import com.streamvault.app.tmdb.TmdbSettings
import com.streamvault.app.tmdb.TmdbTitle
import com.streamvault.domain.model.Category
import com.streamvault.domain.model.ContentType
import com.streamvault.domain.model.Movie
import com.streamvault.domain.model.Series
import com.streamvault.domain.repository.FavoriteRepository
import com.streamvault.domain.repository.MovieRepository
import com.streamvault.domain.repository.PlaybackHistoryRepository
import com.streamvault.domain.repository.ProviderRepository
import com.streamvault.domain.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * One card of the beOUT home: a title of the subscription ([movie] or [series]) and/or its TMDB entry.
 * A TMDB entry without a library item is shown as "not in your subscription".
 */
data class BeoutEntry(
    val tmdb: TmdbTitle? = null,
    val movie: Movie? = null,
    val series: Series? = null,
    val rank: Int? = null
) {
    val available: Boolean get() = movie != null || series != null
    val key: String get() = movie?.let { "m${it.id}" } ?: series?.let { "s${it.id}" } ?: "t${tmdb?.type}${tmdb?.id}"
    val title: String get() = movie?.let { TitleText.clean(it.name) } ?: series?.let { TitleText.clean(it.name) } ?: tmdb?.title.orEmpty()
    val poster: String? get() = tmdb?.poster ?: movie?.posterUrl ?: series?.posterUrl
    val backdrop: String? get() = tmdb?.backdrop ?: movie?.backdropUrl ?: series?.backdropUrl
    val overview: String get() = tmdb?.overview?.takeIf { it.isNotBlank() } ?: movie?.plot ?: series?.plot ?: ""
    val year: String? get() = tmdb?.year?.toString() ?: movie?.year ?: series?.releaseDate?.take(4)
    val rating: Double get() = tmdb?.vote?.takeIf { it > 0 } ?: (movie?.rating ?: series?.rating ?: 0f).toDouble()
}

/** A row of the home. [titleKey] is turned into text by the screen; [arg] fills its placeholder. */
data class BeoutRow(val id: String, val titleKey: String, val arg: String = "", val entries: List<BeoutEntry>, val ranked: Boolean = false)

data class BeoutPlatformTile(val platform: StreamPlatform, val movieGroups: List<Category>, val seriesGroups: List<Category>)

data class BeoutHomeState(
    val providerId: Long? = null,
    val hasKey: Boolean = false,
    val hero: List<BeoutEntry> = emptyList(),
    val rows: List<BeoutRow> = emptyList(),
    val platforms: List<BeoutPlatformTile> = emptyList(),
    val loading: Boolean = true
)

/**
 * beOUT Streams: the home of the web player /connect: hero, Top 10 in your country, platforms, my list, new this week,
 * Top 10 films and series today, because you watched, TMDB lists and genre rows.
 */
@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class BeoutHomeViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val providerRepository: ProviderRepository,
    private val movieRepository: MovieRepository,
    private val seriesRepository: SeriesRepository,
    private val favoriteRepository: FavoriteRepository,
    private val playbackHistoryRepository: PlaybackHistoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BeoutHomeState())
    val state: StateFlow<BeoutHomeState> = _state.asStateFlow()

    /** "movie:<tmdb id>" or "tv:<tmdb id>" → the library item (or NONE). */
    private val matches = ConcurrentHashMap<String, Any>()
    private object NONE

    init {
        TmdbSettings.init(appContext)
        viewModelScope.launch {
            combine(
                providerRepository.getActiveProvider(),
                snapshotFlow { Triple(TmdbSettings.apiKey, TmdbSettings.region, com.streamvault.app.beout.BeoutConfig.revision) }
            ) { provider, settings -> provider?.id to settings }
                .distinctUntilChanged()
                .collectLatest { (providerId, _) ->
                    matches.clear()
                    if (providerId == null) {
                        _state.value = BeoutHomeState(providerId = null, loading = false)
                    } else {
                        load(providerId)
                    }
                }
        }
    }

    private fun addRow(row: BeoutRow) {
        // rows can be hidden from the beOUT panel (home.hidden)
        if (row.entries.isEmpty() || row.id in com.streamvault.app.beout.BeoutConfig.homeHidden) return
        _state.update { s -> s.copy(rows = (s.rows.filterNot { it.id == row.id } + row).sortedBy { ROW_ORDER.indexOf(it.id).let { i -> if (i < 0) 999 else i } }) }
    }

    private suspend fun load(providerId: Long) {
        val hasKey = TmdbSettings.hasKey
        _state.value = BeoutHomeState(providerId = providerId, hasKey = hasKey, loading = true)

        // platforms, my list and new this week work without TMDB
        runCatching { loadPlatforms(providerId) }
        runCatching { loadMyList(providerId) }
        runCatching { loadNewThisWeek(providerId) }

        if (hasKey) {
            runCatching { loadHero(providerId) }
            runCatching { loadTopCountry(providerId) }
            runCatching { addRow(rankedRow(providerId, "top_movies_today", "trending_movie_day")) }
            runCatching { addRow(rankedRow(providerId, "top_series_today", "trending_tv_day")) }
            runCatching { loadBecause(providerId) }
            for ((id, section) in CHARTS) runCatching { addRow(availableRow(providerId, id, section)) }
            for ((id, section) in GENRES) runCatching { addRow(availableRow(providerId, id, section)) }
        }
        // the hero never stays empty: without TMDB (or when TMDB gives nothing) it shows the newest titles
        if (_state.value.hero.isEmpty()) {
            runCatching {
                val fresh = withTimeoutOrNull(8000) { movieRepository.getFreshPreview(providerId, 30).first() }.orEmpty()
                val withArt = fresh.filter { !it.backdropUrl.isNullOrBlank() } + fresh.filter { it.backdropUrl.isNullOrBlank() && !it.posterUrl.isNullOrBlank() }
                _state.update { st -> st.copy(hero = withArt.take(com.streamvault.app.beout.BeoutConfig.heroSlides).map { BeoutEntry(movie = it) }) }
            }
        }
        _state.update { it.copy(loading = false) }
    }

    // ── matching ────────────────────────────────────────────────────────────

    private suspend fun matchMovie(providerId: Long, t: TmdbTitle): Movie? {
        val k = "movie:${t.id}"
        matches[k]?.let { return it as? Movie }
        val found = findInLibrary(t) { q -> movieRepository.searchMovies(providerId, q).first() }
            ?.let { it as Movie }
        matches[k] = found ?: NONE
        return found
    }

    private suspend fun matchSeries(providerId: Long, t: TmdbTitle): Series? {
        val k = "tv:${t.id}"
        matches[k]?.let { return it as? Series }
        val found = findInLibrary(t) { q -> seriesRepository.searchSeries(providerId, q).first() }
            ?.let { it as Series }
        matches[k] = found ?: NONE
        return found
    }

    /** Library search by the TMDB title, then the original title; same TMDB id wins, else same name (and year). */
    private suspend fun findInLibrary(t: TmdbTitle, search: suspend (String) -> List<Any>): Any? {
        for (q in listOf(t.title, t.originalTitle).distinct()) {
            val list = withTimeoutOrNull(5000) { runCatching { search(TitleText.searchTitle(q)) }.getOrNull() }.orEmpty()
            list.firstOrNull { item -> tmdbIdOf(item) == t.id.toLong() }?.let { return it }
            list.firstOrNull { item -> TitleText.same(nameOf(item), yearOf(item), q, t.year) }?.let { return it }
        }
        return null
    }

    private fun tmdbIdOf(item: Any): Long? = when (item) {
        is Movie -> item.tmdbId
        else -> null
    }

    private fun nameOf(item: Any): String = when (item) {
        is Movie -> item.name
        is Series -> item.name
        else -> ""
    }

    private fun yearOf(item: Any): Int? = when (item) {
        is Movie -> item.year?.take(4)?.toIntOrNull() ?: TitleText.yearOf(item.name)
        is Series -> item.releaseDate?.take(4)?.toIntOrNull() ?: TitleText.yearOf(item.name)
        else -> null
    }

    private suspend fun entryFor(providerId: Long, t: TmdbTitle, rank: Int? = null): BeoutEntry =
        if (t.type == "movie") BeoutEntry(tmdb = t, movie = matchMovie(providerId, t), rank = rank)
        else BeoutEntry(tmdb = t, series = matchSeries(providerId, t), rank = rank)

    // ── rows ────────────────────────────────────────────────────────────────

    private suspend fun loadHero(providerId: Long) {
        val chart = TmdbClient.chart("trending_day")
        val slides = ArrayList<BeoutEntry>()
        for ((i, t) in chart.withIndex()) {
            if (slides.size >= 8) break
            if (t.backdrop == null) continue
            val e = entryFor(providerId, t, rank = (i + 1).takeIf { it <= 10 })
            if (e.available) {
                slides += e
                _state.update { it.copy(hero = slides.toList()) }
            }
        }
        if (slides.size < 3) {
            val fresh = withTimeoutOrNull(8000) { movieRepository.getFreshPreview(providerId, 30).first() }.orEmpty()
            val extra = (fresh.filter { !it.backdropUrl.isNullOrBlank() } + fresh.filter { it.backdropUrl.isNullOrBlank() && !it.posterUrl.isNullOrBlank() })
                .map { BeoutEntry(movie = it) }
            _state.update { it.copy(hero = (slides + extra).distinctBy { e -> e.key }.take(com.streamvault.app.beout.BeoutConfig.heroSlides)) }
        }
    }

    /** "Top 10 in your country": the country's streaming list, else the nearest country TMDB knows well. */
    private suspend fun loadTopCountry(providerId: Long) {
        val code = TmdbRegion.current(appContext)
        for (c in TmdbRegion.chain(code)) {
            val list = TmdbClient.chart("region_movies:$c")
            if (list.size >= 10) {
                val entries = list.take(10).mapIndexed { i, t -> entryFor(providerId, t, rank = i + 1) }
                addRow(BeoutRow("top_country", "top_country", TmdbRegion.countryName(c), entries, ranked = true))
                return
            }
        }
    }

    /** A ranked Top 10 (all ten shown; the ones outside the subscription are marked). */
    private suspend fun rankedRow(providerId: Long, id: String, section: String): BeoutRow {
        val list = TmdbClient.chart(section).take(10)
        return BeoutRow(id, id, entries = list.mapIndexed { i, t -> entryFor(providerId, t, rank = i + 1) }, ranked = true)
    }

    /** A TMDB list showing only what the subscription has (hidden when fewer than 4 are found). */
    private suspend fun availableRow(providerId: Long, id: String, section: String): BeoutRow {
        val list = TmdbClient.chart(section, pages = 2)
        val found = ArrayList<BeoutEntry>()
        for (t in list) {
            val e = entryFor(providerId, t)
            if (e.available) found += e
            if (found.size >= 20) break
        }
        return BeoutRow(id, id, entries = if (found.size >= 4) found else emptyList())
    }

    private suspend fun loadBecause(providerId: Long) {
        val last = withTimeoutOrNull(5000) { playbackHistoryRepository.getRecentlyWatchedByProvider(providerId, 20).first() }
            ?.firstOrNull { it.contentType == ContentType.MOVIE || it.contentType == ContentType.SERIES || it.contentType == ContentType.SERIES_EPISODE }
            ?: return
        val type = if (last.contentType == ContentType.MOVIE) "movie" else "tv"
        val name = if (type == "tv" && last.seriesId != null) {
            seriesRepository.getSeriesById(last.seriesId!!)?.name ?: last.title
        } else last.title
        val hit = TmdbClient.search(type, TitleText.searchTitle(name), TitleText.yearOf(name)).firstOrNull() ?: return
        val details = TmdbClient.details(type, hit.id) ?: return
        val found = ArrayList<BeoutEntry>()
        for (t in details.similar) {
            val e = entryFor(providerId, t)
            if (e.available) found += e
        }
        if (found.size >= 3) addRow(BeoutRow("because", "because", TitleText.searchTitle(name), found))
    }

    private suspend fun loadPlatforms(providerId: Long) {
        val movieGroups = withTimeoutOrNull(8000) { movieRepository.getCategories(providerId).first() }.orEmpty()
        val seriesGroups = withTimeoutOrNull(8000) { seriesRepository.getCategories(providerId).first() }.orEmpty()
        val tiles = PlatformCatalog.ALL.map { p ->
            BeoutPlatformTile(
                platform = p,
                movieGroups = movieGroups.filter { !it.isVirtual && PlatformCatalog.matches(p, it.name) },
                seriesGroups = seriesGroups.filter { !it.isVirtual && PlatformCatalog.matches(p, it.name) }
            )
        }.filter { it.movieGroups.isNotEmpty() || it.seriesGroups.isNotEmpty() }
            .sortedByDescending { it.movieGroups.size + it.seriesGroups.size }
        _state.update { it.copy(platforms = tiles) }
    }

    private suspend fun loadMyList(providerId: Long) {
        val favMovies = withTimeoutOrNull(5000) { favoriteRepository.getFavorites(providerId, ContentType.MOVIE).first() }.orEmpty()
        val favSeries = withTimeoutOrNull(5000) { favoriteRepository.getFavorites(providerId, ContentType.SERIES).first() }.orEmpty()
        val movies = if (favMovies.isEmpty()) emptyList() else withTimeoutOrNull(5000) { movieRepository.getMoviesByIds(favMovies.map { it.contentId }).first() }.orEmpty()
        val series = if (favSeries.isEmpty()) emptyList() else withTimeoutOrNull(5000) { seriesRepository.getSeriesByIds(favSeries.map { it.contentId }).first() }.orEmpty()
        // beOUT 1.9: series with an episode added since the viewer last opened them
        val seenIds = com.streamvault.core.ui.beout.NewEpisodes.seenIds()
        if (seenIds.isNotEmpty()) {
            val opened = withTimeoutOrNull(5000) { seriesRepository.getSeriesByIds(seenIds).first() }.orEmpty()
            val fresh = opened.filter { com.streamvault.core.ui.beout.NewEpisodes.isNew(it.id, it.lastModified) }
            if (fresh.isNotEmpty()) addRow(BeoutRow("new_episodes", "new_episodes", entries = fresh.map { BeoutEntry(series = it) }))
        }
        addRow(BeoutRow("my_list", "my_list", entries = movies.map { BeoutEntry(movie = it) } + series.map { BeoutEntry(series = it) }))
    }

    private suspend fun loadNewThisWeek(providerId: Long) {
        val now = System.currentTimeMillis()
        fun ms(v: Long) = if (v in 1 until 100_000_000_000L) v * 1000 else v
        val week = 7L * 24 * 60 * 60 * 1000
        val movies = withTimeoutOrNull(8000) { movieRepository.getFreshPreview(providerId, 40).first() }.orEmpty()
        val series = withTimeoutOrNull(8000) { seriesRepository.getFreshPreview(providerId, 40).first() }.orEmpty()
        val newMovies = movies.filter { it.addedAt > 0 && now - ms(it.addedAt) < week }
        val entries = newMovies.map { BeoutEntry(movie = it) } + series.take(20).map { BeoutEntry(series = it) }.takeIf { newMovies.isNotEmpty() }.orEmpty()
        addRow(BeoutRow("new_week", "new_week", entries = entries.ifEmpty { movies.take(20).map { BeoutEntry(movie = it) } }))
    }

    companion object {
        /** Order of the rows, as on the web player's home. */
        val ROW_ORDER = listOf(
            "top_country", "my_list", "new_week", "top_movies_today", "top_series_today", "because",
            "top_rated_movies", "top_rated_tv", "now_playing",
            "genre_action", "genre_comedy", "genre_drama", "genre_horror", "genre_animation", "genre_romance"
        )
        val CHARTS = listOf(
            "top_rated_movies" to "top_rated_movies",
            "top_rated_tv" to "top_rated_tv",
            "now_playing" to "now_playing"
        )
        val GENRES = listOf(
            "genre_action" to "genre_movie:28",
            "genre_comedy" to "genre_movie:35",
            "genre_drama" to "genre_movie:18",
            "genre_horror" to "genre_movie:27",
            "genre_animation" to "genre_movie:16",
            "genre_romance" to "genre_movie:10749"
        )
    }
}
