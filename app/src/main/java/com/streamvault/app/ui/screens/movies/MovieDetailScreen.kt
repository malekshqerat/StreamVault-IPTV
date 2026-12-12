package com.streamvault.app.ui.screens.movies

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.device.rememberIsTelevisionDevice
import com.streamvault.app.ui.components.rememberCrossfadeImageModel
import com.streamvault.app.util.formatPositionMs
import com.streamvault.app.ui.components.shell.ContentMetadataStrip
import com.streamvault.app.ui.components.shell.ExternalRatingsStrip
import com.streamvault.app.ui.components.shell.StatusPill
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.design.requestFocusSafely
import com.streamvault.app.ui.model.formatVodRatingLabel
import com.streamvault.domain.model.ExternalRatings
import com.streamvault.domain.model.Movie
import com.streamvault.app.ui.interaction.TvClickableSurface
import com.streamvault.app.ui.interaction.TvButton
import com.streamvault.app.ui.interaction.TvIconButton
import com.streamvault.app.ui.components.MovieCard
import com.streamvault.app.ui.screens.beout.BeoutDetailFrame
import com.streamvault.app.ui.screens.beout.BeoutDetailHero
import com.streamvault.app.ui.screens.beout.BeoutPill
import com.streamvault.app.ui.screens.beout.BeoutSectionTitle

@Composable
fun MovieDetailScreen(
    onPlay: (Movie) -> Unit,
    onBack: () -> Unit,
    viewModel: MovieDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val movie = uiState.movie

    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppColors.Canvas),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.movie_loading_details), color = AppColors.TextSecondary)
            }
        }

        movie == null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppColors.Canvas),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.error ?: stringResource(R.string.movie_not_found),
                    color = AppColors.Live
                )
            }
        }

        else -> {
            MovieDetailContent(
                movie = movie,
                hasResume = uiState.hasResume,
                resumePositionMs = uiState.resumePositionMs,
                externalRatings = uiState.externalRatings,
                isLoadingExternalRatings = uiState.isLoadingExternalRatings,
                relatedContent = uiState.relatedContent,
                onPlay = { onPlay(movie) },
                onToggleFavorite = viewModel::toggleFavorite,
                onRelatedClick = onPlay,
                onBack = onBack
            )
        }
    }
}

@Composable
private fun MovieDetailContent(
    movie: Movie,
    hasResume: Boolean,
    resumePositionMs: Long,
    externalRatings: ExternalRatings,
    isLoadingExternalRatings: Boolean,
    relatedContent: List<Movie>,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRelatedClick: (Movie) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val playButtonFocusRequester = remember { FocusRequester() }
    val myList = stringResource(R.string.beout_row_my_list)

    LaunchedEffect(movie.id) {
        playButtonFocusRequester.requestFocusSafely(
            tag = "MovieDetailScreen",
            target = "Play button"
        )
    }

    // TMDB backdrop and logo when a key is set (the provider's picture otherwise)
    val art by androidx.compose.runtime.produceState<com.streamvault.app.tmdb.TmdbArt?>(null, movie.id) {
        value = runCatching { com.streamvault.app.tmdb.TmdbClient.art("movie", movie.name, movie.year?.take(4)?.toIntOrNull(), movie.tmdbId) }.getOrNull()
    }

    // beOUT Cinema: one details page for every title, on the full-screen picture
    BeoutDetailFrame(backdropUrl = art?.backdrop ?: movie.backdropUrl ?: movie.posterUrl) {
        item(key = "hero") {
            BeoutDetailHero(
                label = stringResource(R.string.badge_movie),
                title = com.streamvault.app.tmdb.TitleText.clean(movie.name),
                logoUrl = art?.logo,
                rating = movie.rating,
                meta = listOf(movie.year.orEmpty(), movie.duration.orEmpty(), movie.genre.orEmpty()),
                overview = movie.plot?.ifBlank { null } ?: stringResource(R.string.movie_plot_fallback),
                extra = {
                    ExternalRatingsStrip(ratings = externalRatings, isLoading = isLoadingExternalRatings)
                }
            ) {
                BeoutPill(
                    text = "▶  " + if (hasResume) {
                        stringResource(R.string.movie_detail_resume_from, formatPositionMs(resumePositionMs))
                    } else {
                        stringResource(R.string.movie_detail_play)
                    },
                    main = true,
                    modifier = Modifier.focusRequester(playButtonFocusRequester),
                    onClick = onPlay
                )
                if (!movie.youtubeTrailer.isNullOrBlank()) {
                    BeoutPill(text = stringResource(R.string.movie_detail_trailer), main = false) {
                        resolveTrailerUrl(movie.youtubeTrailer)?.let { trailerUrl ->
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl)))
                            }
                        }
                    }
                }
                BeoutPill(
                    text = (if (movie.isFavorite) "✓  " else "+  ") + myList,
                    main = false,
                    onClick = onToggleFavorite
                )
            }
        }
        item(key = "facts") { MovieFactGrid(movie = movie) }
        if (relatedContent.isNotEmpty()) {
            item(key = "related_title") { BeoutSectionTitle(stringResource(R.string.movie_detail_related)) }
            item(key = "related") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(relatedContent, key = { it.id }) { related ->
                        MovieCard(
                            movie = related,
                            onClick = { onRelatedClick(related) },
                            width = 140.dp,
                            height = 210.dp
                        )
                    }
                }
            }
        }
    }
}

private fun resolveTrailerUrl(rawTrailer: String?): String? {
    val trailer = rawTrailer?.trim().orEmpty()
    if (trailer.isBlank()) return null
    return when {
        trailer.startsWith("http://", ignoreCase = true) || trailer.startsWith("https://", ignoreCase = true) -> trailer
        trailer.startsWith("youtu.be/", ignoreCase = true) -> "https://$trailer"
        trailer.startsWith("www.youtube.com/", ignoreCase = true) || trailer.startsWith("youtube.com/", ignoreCase = true) -> "https://$trailer"
        else -> "https://www.youtube.com/watch?v=$trailer"
    }
}

@Composable
private fun MovieFactGrid(movie: Movie) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MovieFactRow(label = stringResource(R.string.movie_detail_director), value = movie.director)
        MovieFactRow(label = stringResource(R.string.movie_detail_release_date), value = movie.releaseDate)
        MovieFactRow(label = stringResource(R.string.movie_detail_cast), value = movie.cast)
    }
}

@Composable
private fun MovieFactRow(
    label: String,
    value: String?
) {
    val resolvedValue = value?.takeIf { it.isNotBlank() } ?: return
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = AppColors.TextTertiary,
            modifier = Modifier.width(150.dp)
        )
        Text(
            text = resolvedValue,
            style = MaterialTheme.typography.bodyLarge,
            color = AppColors.TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
