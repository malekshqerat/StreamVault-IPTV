package com.streamvault.app.ui.screens.beout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.app.tmdb.TitleText
import com.streamvault.app.tmdb.TmdbClient
import com.streamvault.domain.model.ContentType
import com.streamvault.domain.repository.MovieRepository
import com.streamvault.domain.repository.PlaybackHistoryRepository
import com.streamvault.domain.repository.ProviderRepository
import com.streamvault.domain.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/** One picture of the screensaver: a title of the subscription with its wide picture when there is one. */
data class SaverSlide(
    val title: String,
    val meta: String,
    val rating: Float,
    val image: String,
    val wide: Boolean
)

data class SaverContinue(val title: String, val subtitle: String, val progress: Float, val image: String?)

data class SaverState(
    val slides: List<SaverSlide> = emptyList(),
    val continueWatching: SaverContinue? = null,
    val match: BeoutMatch? = null,
    val loaded: Boolean = false
)

/** beOUT 1.10.1: what the screensaver shows — pictures of the subscription, the last title watched and tonight's match. */
@HiltViewModel
class BeoutScreensaverViewModel @Inject constructor(
    private val providerRepository: ProviderRepository,
    private val movieRepository: MovieRepository,
    private val seriesRepository: SeriesRepository,
    private val playbackHistoryRepository: PlaybackHistoryRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SaverState())
    val state: StateFlow<SaverState> = _state.asStateFlow()
    private var loadedAt = 0L

    private val http by lazy {
        OkHttpClient.Builder().connectTimeout(8, TimeUnit.SECONDS).readTimeout(12, TimeUnit.SECONDS).build()
    }

    /** Loads once, then again at most every 30 minutes. */
    fun load() {
        val now = System.currentTimeMillis()
        if (_state.value.loaded && now - loadedAt < 30 * 60_000L) return
        loadedAt = now
        viewModelScope.launch {
            val providerId = withTimeoutOrNull(4000) { providerRepository.getActiveProvider().first()?.id }
            val slides = if (providerId == null) emptyList() else buildSlides(providerId)
            val cont = if (providerId == null) null else loadContinue(providerId)
            _state.value = SaverState(slides = slides, continueWatching = cont, match = _state.value.match, loaded = true)
            val match = withContext(Dispatchers.IO) {
                runCatching { fetchBeoutMatches(http) }.getOrNull()
            }?.let { pickMatch(it, System.currentTimeMillis()) }
            _state.value = _state.value.copy(match = match)
        }
    }

    private suspend fun buildSlides(providerId: Long): List<SaverSlide> {
        val movies = withTimeoutOrNull(5000) { movieRepository.getTopRatedPreview(providerId, 24).first() }.orEmpty() +
            withTimeoutOrNull(5000) { movieRepository.getFreshPreview(providerId, 16).first() }.orEmpty()
        val series = withTimeoutOrNull(5000) { seriesRepository.getTopRatedPreview(providerId, 16).first() }.orEmpty()
        data class Raw(val type: String, val name: String, val year: String?, val rating: Float, val backdrop: String?, val poster: String?, val tmdbId: Long?)
        val raw = (movies.distinctBy { it.id }.map { Raw("movie", it.name, it.year ?: it.releaseDate?.take(4), it.rating, it.backdropUrl, it.posterUrl, it.tmdbId) } +
            series.map { Raw("tv", it.name, it.releaseDate?.take(4), it.rating, it.backdropUrl, it.posterUrl, it.tmdbId) })
            .shuffled()
            .take(24)
        var tmdbLookups = 0
        return raw.mapNotNull { r ->
            var wide = r.backdrop?.takeIf { it.isNotBlank() }
            if (wide == null && tmdbLookups < 12 && TmdbClient.available()) {
                tmdbLookups++
                wide = runCatching { TmdbClient.art(r.type, r.name, r.year?.toIntOrNull(), r.tmdbId)?.backdrop }.getOrNull()
            }
            val image = wide ?: r.poster?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            SaverSlide(
                title = TitleText.display(r.name),
                meta = r.year.orEmpty(),
                rating = r.rating,
                image = image,
                wide = wide != null
            )
        }.sortedByDescending { it.wide }
    }

    private suspend fun loadContinue(providerId: Long): SaverContinue? {
        val last = withTimeoutOrNull(4000) { playbackHistoryRepository.getRecentlyWatchedByProvider(providerId, 6).first() }
            .orEmpty()
            .firstOrNull { it.contentType != ContentType.LIVE && it.totalDurationMs > 0 && it.resumePositionMs < it.totalDurationMs * 0.95 }
            ?: return null
        val parts = TitleText.episode(last.title)
        val sub = listOfNotNull(
            last.seasonNumber?.let { "S$it" },
            last.episodeNumber?.let { "E$it" }
        ).joinToString(" ")
        return SaverContinue(
            title = parts.name,
            subtitle = sub,
            progress = (last.resumePositionMs.toFloat() / last.totalDurationMs).coerceIn(0f, 1f),
            image = last.posterUrl
        )
    }

    /** A live match first, else the next one starting within 12 hours. */
    private fun pickMatch(all: List<BeoutMatch>, now: Long): BeoutMatch? =
        all.firstOrNull { it.live } ?: all.firstOrNull { it.startMs > now && it.startMs - now < 12 * 3_600_000L }
}
