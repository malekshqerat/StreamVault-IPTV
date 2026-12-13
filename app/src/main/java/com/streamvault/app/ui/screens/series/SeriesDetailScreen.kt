package com.streamvault.app.ui.screens.series

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.device.rememberIsTelevisionDevice
import com.streamvault.app.ui.components.rememberCrossfadeImageModel
import com.streamvault.app.util.formatPositionMs
import com.streamvault.app.ui.components.shell.ContentMetadataStrip
import com.streamvault.app.ui.components.shell.EpisodeRowCard
import com.streamvault.app.ui.components.shell.ExternalRatingsStrip
import com.streamvault.app.ui.components.shell.StatusPill
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.model.formatVodRatingLabel
import com.streamvault.domain.model.Episode
import com.streamvault.domain.model.ExternalRatings
import com.streamvault.domain.model.Season
import com.streamvault.domain.model.Series
import com.streamvault.app.ui.interaction.TvClickableSurface
import com.streamvault.app.ui.interaction.TvButton
import com.streamvault.app.ui.interaction.TvIconButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.streamvault.app.ui.design.requestFocusSafely
import com.streamvault.app.ui.screens.beout.BeoutChip
import com.streamvault.app.ui.screens.beout.BeoutDetailFrame
import com.streamvault.app.ui.screens.beout.BeoutDetailHero
import com.streamvault.app.ui.screens.beout.BeoutEpisodeCard
import com.streamvault.app.ui.screens.beout.BeoutPill
import com.streamvault.app.ui.screens.beout.BeoutSectionTitle

private const val EPISODE_DETAIL_PAGE_SIZE = 100

@Composable
fun SeriesDetailScreen(
    onEpisodeClick: (Episode) -> Unit,
    onResumeClick: ((Episode) -> Unit)? = null,
    onBack: () -> Unit,
    viewModel: SeriesDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val series = uiState.series

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Canvas),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.series_loading_details), color = AppColors.TextSecondary)
        }
        return
    }

    if (series == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Canvas),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = uiState.error ?: stringResource(R.string.series_not_found),
                color = AppColors.Live
            )
        }
        return
    }

    SeriesDetailContent(
        series = series,
        selectedSeason = uiState.selectedSeason,
        resumeEpisode = uiState.resumeEpisode,
        unwatchedEpisodeCount = uiState.unwatchedEpisodeCount,
        externalRatings = uiState.externalRatings,
        isLoadingExternalRatings = uiState.isLoadingExternalRatings,
        onSeasonSelected = viewModel::selectSeason,
        onEpisodeClick = onEpisodeClick,
        onResumeClick = onResumeClick ?: onEpisodeClick,
        onToggleFavorite = viewModel::toggleFavorite,
        onBack = onBack
    )
}

@Composable
private fun SeriesDetailContent(
    series: Series,
    selectedSeason: Season?,
    resumeEpisode: Episode?,
    unwatchedEpisodeCount: Int,
    externalRatings: ExternalRatings,
    isLoadingExternalRatings: Boolean,
    onSeasonSelected: (Season) -> Unit,
    onEpisodeClick: (Episode) -> Unit,
    onResumeClick: (Episode) -> Unit,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val myList = stringResource(R.string.beout_row_my_list)
    var visibleEpisodeLimit by remember(selectedSeason?.seasonNumber) {
        mutableStateOf(EPISODE_DETAIL_PAGE_SIZE)
    }
    val visibleEpisodes = selectedSeason?.episodes.orEmpty().take(visibleEpisodeLimit)
    val playRequester = remember { FocusRequester() }
    val firstEpisode = series.seasons.firstOrNull()?.episodes?.firstOrNull()
    val mainEpisode = resumeEpisode ?: firstEpisode
    LaunchedEffect(series.id, mainEpisode != null) {
        if (mainEpisode != null) playRequester.requestFocusSafely(tag = "SeriesDetailScreen", target = "Play button")
    }

    // TMDB backdrop and logo when a key is set (the provider's picture otherwise)
    val art by androidx.compose.runtime.produceState<com.streamvault.app.tmdb.TmdbArt?>(null, series.id) {
        value = runCatching { com.streamvault.app.tmdb.TmdbClient.art("tv", series.name, series.releaseDate?.take(4)?.toIntOrNull(), series.tmdbId) }.getOrNull()
    }

    // beOUT Cinema: the same details page as films, with seasons and episode cards
    BeoutDetailFrame(backdropUrl = art?.backdrop ?: series.backdropUrl ?: series.posterUrl) {
        item(key = "hero") {
            BeoutDetailHero(
                label = stringResource(R.string.badge_series),
                title = com.streamvault.app.tmdb.TitleText.clean(series.name),
                logoUrl = art?.logo,
                rating = series.rating,
                meta = listOf(
                    series.releaseDate.orEmpty().take(4),
                    if (series.seasons.isNotEmpty()) stringResource(R.string.beout_seasons, series.seasons.size) else "",
                    series.genre.orEmpty(),
                    if (unwatchedEpisodeCount > 0) stringResource(R.string.series_unwatched_badge, unwatchedEpisodeCount) else ""
                ),
                overview = series.plot?.ifBlank { null } ?: stringResource(R.string.series_plot_fallback),
                extra = {
                    ExternalRatingsStrip(ratings = externalRatings, isLoading = isLoadingExternalRatings)
                }
            ) {
                mainEpisode?.let { ep ->
                    val hasProgress = ep.watchProgress > 5000L
                    BeoutPill(
                        text = "▶  " + if (hasProgress) {
                            stringResource(R.string.series_detail_resume, ep.seasonNumber, ep.episodeNumber, formatPositionMs(ep.watchProgress))
                        } else {
                            stringResource(R.string.series_detail_play_episode, ep.seasonNumber, ep.episodeNumber)
                        },
                        main = true,
                        modifier = Modifier.focusRequester(playRequester),
                        onClick = { onResumeClick(ep) }
                    )
                }
                // beOUT 1.9: "My list" and the trailer, as on films
                BeoutPill(
                    text = (if (series.isFavorite) "\u2713  " else "+  ") + myList,
                    main = false,
                    onClick = onToggleFavorite
                )
                series.youtubeTrailer?.trim()?.takeIf { it.isNotBlank() }?.let { raw ->
                    BeoutPill(text = stringResource(R.string.movie_detail_trailer), main = false) {
                        val url = when {
                            raw.startsWith("http", ignoreCase = true) -> raw
                            raw.contains("youtu", ignoreCase = true) -> "https://" + raw.removePrefix("//")
                            else -> "https://www.youtube.com/watch?v=$raw"
                        }
                        runCatching {
                            context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
                        }
                    }
                }
            }
        }

        if (series.seasons.size > 1) {
            item(key = "seasons") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(series.seasons, key = { it.seasonNumber }) { season ->
                        BeoutChip(
                            // one wording for every season (providers mix "Sezon 1" and "Season 2")
                            text = stringResource(R.string.beout_season_n, season.seasonNumber),
                            selected = season == selectedSeason,
                            onClick = { onSeasonSelected(season) }
                        )
                    }
                }
            }
        }

        selectedSeason?.let { season ->
            item(key = "episodes_title") {
                BeoutSectionTitle(stringResource(R.string.series_episodes, season.episodes.size))
            }
            item(key = "episodes_" + season.seasonNumber) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    items(visibleEpisodes, key = { it.id }) { episode ->
                        BeoutEpisodeCard(
                            episode = episode,
                            fallbackImage = series.backdropUrl ?: series.posterUrl,
                            onClick = { onEpisodeClick(episode) }
                        )
                    }
                    if (visibleEpisodes.size < season.episodes.size) {
                        item(key = "more") {
                            BeoutPill(
                                text = stringResource(R.string.library_load_more, visibleEpisodes.size, season.episodes.size),
                                main = false,
                                onClick = {
                                    visibleEpisodeLimit = (visibleEpisodeLimit + EPISODE_DETAIL_PAGE_SIZE)
                                        .coerceAtMost(season.episodes.size)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeasonChip(
    season: Season,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    TvClickableSurface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(999.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (isSelected) AppColors.BrandMuted else AppColors.SurfaceElevated,
            contentColor = AppColors.TextPrimary,
            focusedContainerColor = AppColors.SurfaceEmphasis,
            focusedContentColor = AppColors.TextPrimary
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) AppColors.Brand else AppColors.Outline),
                shape = RoundedCornerShape(999.dp)
            ),
            focusedBorder = Border(
                border = androidx.compose.foundation.BorderStroke(2.dp, AppColors.Focus),
                shape = RoundedCornerShape(999.dp)
            )
        )
    ) {
        Text(
            text = season.name,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun EpisodeItem(
    episode: Episode,
    onClick: () -> Unit
) {
    TvClickableSurface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(18.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = AppColors.SurfaceElevated,
            focusedContainerColor = AppColors.SurfaceEmphasis
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        EpisodeRowCard(
            episode = episode,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
