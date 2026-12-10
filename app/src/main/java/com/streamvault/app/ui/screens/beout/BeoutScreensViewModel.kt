package com.streamvault.app.ui.screens.beout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.app.tmdb.PlatformCatalog
import com.streamvault.app.tmdb.TitleText
import com.streamvault.app.tmdb.TmdbClient
import com.streamvault.app.tmdb.TmdbDetails
import com.streamvault.app.tmdb.TmdbPerson
import com.streamvault.domain.model.ContentType
import com.streamvault.domain.model.Movie
import com.streamvault.domain.model.Series
import com.streamvault.domain.repository.FavoriteRepository
import com.streamvault.domain.repository.MovieRepository
import com.streamvault.domain.repository.ProviderRepository
import com.streamvault.domain.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/** State of the TMDB title page: the TMDB data and, when the subscription has it, the library item. */
data class BeoutDetailState(
    val loading: Boolean = true,
    val details: TmdbDetails? = null,
    val movie: Movie? = null,
    val series: Series? = null,
    val failed: Boolean = false
)

data class BeoutPersonState(val loading: Boolean = true, val person: TmdbPerson? = null, val failed: Boolean = false)

/** A group row of a platform page or of My list. */
data class BeoutGroupRow(val title: String, val entries: List<BeoutEntry>)

data class BeoutListState(val loading: Boolean = true, val rows: List<BeoutGroupRow> = emptyList())

/** beOUT Streams: TMDB title page, person page, platform page and My list. */
@HiltViewModel
class BeoutScreensViewModel @Inject constructor(
    private val providerRepository: ProviderRepository,
    private val movieRepository: MovieRepository,
    private val seriesRepository: SeriesRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _detail = MutableStateFlow(BeoutDetailState())
    val detail: StateFlow<BeoutDetailState> = _detail.asStateFlow()

    private val _person = MutableStateFlow(BeoutPersonState())
    val person: StateFlow<BeoutPersonState> = _person.asStateFlow()

    private val _list = MutableStateFlow(BeoutListState())
    val list: StateFlow<BeoutListState> = _list.asStateFlow()

    private suspend fun providerId(): Long? = withTimeoutOrNull(5000) { providerRepository.getActiveProvider().first() }?.id

    fun loadDetail(type: String, id: Int) {
        viewModelScope.launch {
            _detail.value = BeoutDetailState(loading = true)
            val d = TmdbClient.details(type, id)
            if (d == null) {
                _detail.value = BeoutDetailState(loading = false, failed = true)
                return@launch
            }
            _detail.value = BeoutDetailState(loading = false, details = d)
            val pid = providerId() ?: return@launch
            val t = d.title
            for (q in listOf(t.title, t.originalTitle).distinct()) {
                val query = TitleText.searchTitle(q)
                if (type == "movie") {
                    val list = withTimeoutOrNull(5000) { runCatching { movieRepository.searchMovies(pid, query).first() }.getOrNull() }.orEmpty()
                    val hit = list.firstOrNull { it.tmdbId == t.id.toLong() }
                        ?: list.firstOrNull { TitleText.same(it.name, it.year?.take(4)?.toIntOrNull() ?: TitleText.yearOf(it.name), q, t.year) }
                    if (hit != null) { _detail.value = _detail.value.copy(movie = hit); return@launch }
                } else {
                    val list = withTimeoutOrNull(5000) { runCatching { seriesRepository.searchSeries(pid, query).first() }.getOrNull() }.orEmpty()
                    val hit = list.firstOrNull { TitleText.same(it.name, it.releaseDate?.take(4)?.toIntOrNull() ?: TitleText.yearOf(it.name), q, t.year) }
                    if (hit != null) { _detail.value = _detail.value.copy(series = hit); return@launch }
                }
            }
        }
    }

    fun loadPerson(id: Int) {
        viewModelScope.launch {
            _person.value = BeoutPersonState(loading = true)
            val p = TmdbClient.person(id)
            _person.value = if (p == null) BeoutPersonState(loading = false, failed = true) else BeoutPersonState(loading = false, person = p)
        }
    }

    /** A platform: every movie and series group whose name matches it, newest titles first in each group. */
    fun loadPlatform(platformId: String) {
        viewModelScope.launch {
            _list.value = BeoutListState(loading = true)
            val platform = PlatformCatalog.byId(platformId)
            val pid = providerId()
            if (platform == null || pid == null) {
                _list.value = BeoutListState(loading = false)
                return@launch
            }
            val rows = ArrayList<BeoutGroupRow>()
            val movieGroups = withTimeoutOrNull(8000) { movieRepository.getCategories(pid).first() }.orEmpty()
                .filter { !it.isVirtual && PlatformCatalog.matches(platform, it.name) }
            val seriesGroups = withTimeoutOrNull(8000) { seriesRepository.getCategories(pid).first() }.orEmpty()
                .filter { !it.isVirtual && PlatformCatalog.matches(platform, it.name) }
            for (g in seriesGroups) {
                val items = withTimeoutOrNull(10000) { seriesRepository.getSeriesByCategoryPreview(pid, g.id, 40).first() }.orEmpty()
                if (items.isNotEmpty()) {
                    rows += BeoutGroupRow(g.name, items.map { BeoutEntry(series = it) })
                    _list.value = BeoutListState(loading = true, rows = rows.toList())
                }
            }
            for (g in movieGroups) {
                val items = withTimeoutOrNull(10000) { movieRepository.getMoviesByCategoryPreview(pid, g.id, 40).first() }.orEmpty()
                if (items.isNotEmpty()) {
                    rows += BeoutGroupRow(g.name, items.map { BeoutEntry(movie = it) })
                    _list.value = BeoutListState(loading = true, rows = rows.toList())
                }
            }
            _list.value = BeoutListState(loading = false, rows = rows)
        }
    }

    /** My list: saved films and series. The screen gives the row titles. */
    fun loadMyList(moviesTitle: String, seriesTitle: String) {
        viewModelScope.launch {
            _list.value = BeoutListState(loading = true)
            val pid = providerId()
            if (pid == null) {
                _list.value = BeoutListState(loading = false)
                return@launch
            }
            val favMovies = withTimeoutOrNull(5000) { favoriteRepository.getFavorites(pid, ContentType.MOVIE).first() }.orEmpty()
            val favSeries = withTimeoutOrNull(5000) { favoriteRepository.getFavorites(pid, ContentType.SERIES).first() }.orEmpty()
            val movies = if (favMovies.isEmpty()) emptyList() else withTimeoutOrNull(5000) { movieRepository.getMoviesByIds(favMovies.map { it.contentId }).first() }.orEmpty()
            val series = if (favSeries.isEmpty()) emptyList() else withTimeoutOrNull(5000) { seriesRepository.getSeriesByIds(favSeries.map { it.contentId }).first() }.orEmpty()
            _list.value = BeoutListState(
                loading = false,
                rows = listOfNotNull(
                    BeoutGroupRow(moviesTitle, movies.map { BeoutEntry(movie = it) }).takeIf { movies.isNotEmpty() },
                    BeoutGroupRow(seriesTitle, series.map { BeoutEntry(series = it) }).takeIf { series.isNotEmpty() }
                )
            )
        }
    }
}
