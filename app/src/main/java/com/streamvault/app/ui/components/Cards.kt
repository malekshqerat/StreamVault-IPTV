package com.streamvault.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import com.streamvault.app.ui.design.LocalAppShapes
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.ui.components.rememberCrossfadeImageModel
import com.streamvault.app.ui.components.shell.MoviePosterCard
import com.streamvault.app.ui.components.shell.SeriesPosterCard
import com.streamvault.app.ui.components.shell.StatusPill
import com.streamvault.app.ui.model.formatVodRatingLabel
import com.streamvault.app.ui.theme.AccentAmber
import com.streamvault.app.ui.theme.AccentCyan
import com.streamvault.app.ui.theme.AccentRed
import com.streamvault.app.ui.theme.FocusBorder
import com.streamvault.app.ui.theme.GradientOverlayBottom
import com.streamvault.app.ui.theme.Primary
import com.streamvault.app.ui.theme.Surface
import com.streamvault.app.ui.theme.SurfaceElevated
import com.streamvault.app.ui.theme.SurfaceHighlight
import com.streamvault.app.ui.theme.TextPrimary
import com.streamvault.app.ui.theme.TextSecondary
import com.streamvault.app.ui.theme.TextTertiary
import com.streamvault.domain.model.Channel
import com.streamvault.domain.model.Movie
import com.streamvault.domain.model.Series
import com.streamvault.app.ui.design.FocusSpec
import com.streamvault.app.ui.interaction.mouseClickable
import com.streamvault.app.ui.interaction.rememberTvInteractionSounds

private object ChannelProgressTicker {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val nowMs = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(30_000L)
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 30_000L),
        initialValue = System.currentTimeMillis()
    )
}

@Composable
fun FocusableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    width: Dp = 160.dp,
    height: Dp = 240.dp,
    isReorderMode: Boolean = false,
    isDragging: Boolean = false,
    semanticsDescription: String? = null,
    semanticsStateDescription: String? = null,
    content: @Composable BoxScope.(Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val sounds = rememberTvInteractionSounds()
    val focusRequester = remember { androidx.compose.ui.focus.FocusRequester() }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) {
            if (isReorderMode && !isDragging) 1f else FocusSpec.FocusedScale
        } else {
            if (isDragging) FocusSpec.FocusedScale else 1f
        },
        animationSpec = tween(durationMillis = 160),
        label = "cardScale"
    )

    Surface(
        onClick = {
            sounds.playSelect()
            onClick()
        },
        onLongClick = onLongClick,
        modifier = modifier
            .focusRequester(focusRequester)
            .width(width)
            .height(height)
            .mouseClickable(
                focusRequester = focusRequester,
                onLongClick = onLongClick,
                onClick = {
                    sounds.playSelect()
                    onClick()
                }
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics(mergeDescendants = true) {
                semanticsDescription?.let { contentDescription = it }
                semanticsStateDescription?.let { stateDescription = it }
            }
            .onFocusChanged {
                if (it.isFocused && !isFocused) {
                    sounds.playNavigate()
                }
                isFocused = it.isFocused
            },
        // beOUT Signature: cut corner, a white-fuchsia-violet ring and a soft glow on the focused card
        shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Card),
        scale = ClickableSurfaceDefaults.scale(
            focusedScale = 1f,
            pressedScale = FocusSpec.PressedScale
        ),
        glow = ClickableSurfaceDefaults.glow(
            focusedGlow = androidx.tv.material3.Glow(
                elevationColor = com.streamvault.app.ui.design.AppColors.BrandFuchsia.copy(alpha = 0.5f),
                elevation = 18.dp
            )
        ),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Surface,
            focusedContainerColor = SurfaceHighlight
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = BorderStroke(0.dp, Color.Transparent),
                shape = com.streamvault.app.ui.design.BeoutShapes.Card
            ),
            focusedBorder = Border(
                border = if (isDragging) BorderStroke(4.dp, AccentAmber) else BorderStroke(3.dp, com.streamvault.app.ui.design.AppColors.FocusRing),
                shape = com.streamvault.app.ui.design.BeoutShapes.Card
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            content(isFocused)
            // beOUT 2: no light sweep, the white ring and glow mark the focus
        }
    }
}

@Composable
fun ChannelCard(
    channel: Channel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isLocked: Boolean = false,
    isReorderMode: Boolean = false,
    isDragging: Boolean = false,
    isRecording: Boolean = false,
    isScheduledRecording: Boolean = false
) {
    val nowMs by ChannelProgressTicker.nowMs.collectAsStateWithLifecycle()
    val channelCardShape = LocalAppShapes.current.small
    val channelDescription = buildString {
        append(
            channel.number.takeIf { it > 0 }?.let {
                stringResource(R.string.a11y_channel_with_number, it, channel.name)
            } ?: channel.name
        )
        if (!isLocked) {
            channel.currentProgram?.title?.takeIf { it.isNotBlank() }?.let {
                append(". ")
                append(stringResource(R.string.a11y_now_playing, it))
            }
            if (channel.isFavorite) {
                append(". ")
                append(stringResource(R.string.a11y_favorite))
            }
            if (channel.catchUpSupported) {
                append(". ")
                append(stringResource(R.string.a11y_catch_up_available))
            }
        }
    }
    FocusableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier,
        width = 220.dp,
        height = 124.dp,
        isReorderMode = isReorderMode,
        isDragging = isDragging,
        semanticsDescription = channelDescription,
        semanticsStateDescription = if (isLocked) stringResource(R.string.a11y_locked) else null
    ) { isFocused ->
        if (!isLocked) {
            ChannelLogoBadge(
                channelName = channel.name,
                logoUrl = channel.logoUrl,
                shape = channelCardShape,
                textStyle = MaterialTheme.typography.titleMedium,
                textColor = TextSecondary,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, GradientOverlayBottom)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = if (isLocked) stringResource(R.string.card_locked_channel) else channel.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (isFocused) TextPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!isLocked) {
                channel.currentProgram?.let { program ->
                    Text(
                        text = program.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val totalDuration = program.endTime - program.startTime
                    val elapsed = nowMs - program.startTime
                    val progress = if (totalDuration > 0) elapsed.toFloat() / totalDuration else 0f

                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp)),
                        color = AccentCyan,
                        trackColor = SurfaceHighlight
                    )
                }
            }
        }

        if (!isLocked) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (channel.isFavorite) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = AccentAmber,
                        modifier = Modifier.size(14.dp)
                    )
                }
                if (channel.errorCount > 0) {
                    StatusPill(label = stringResource(R.string.badge_error), containerColor = AccentRed, cornerRadius = 4.dp, horizontalPadding = 6.dp, verticalPadding = 2.dp)
                }
                if (channel.catchUpSupported) {
                    StatusPill(label = stringResource(R.string.badge_catch_up), containerColor = Primary, cornerRadius = 4.dp, horizontalPadding = 6.dp, verticalPadding = 2.dp)
                }
                if (isRecording) {
                    StatusPill(label = stringResource(R.string.badge_recording), containerColor = AccentRed, cornerRadius = 4.dp, horizontalPadding = 6.dp, verticalPadding = 2.dp)
                } else if (isScheduledRecording) {
                    StatusPill(label = stringResource(R.string.badge_scheduled), containerColor = AccentAmber, cornerRadius = 4.dp, horizontalPadding = 6.dp, verticalPadding = 2.dp)
                }
                StatusPill(
                    label = stringResource(R.string.card_live_badge),
                    containerColor = AccentRed,
                    cornerRadius = 4.dp,
                    horizontalPadding = 6.dp,
                    verticalPadding = 2.dp
                )
            }
        }

        if (isLocked) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                StatusPill(label = stringResource(R.string.home_locked_short), containerColor = SurfaceHighlight, cornerRadius = 4.dp, horizontalPadding = 6.dp, verticalPadding = 2.dp)
            }
        }
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isLocked: Boolean = false,
    watchProgress: Float = 0f,
    isReorderMode: Boolean = false,
    isDragging: Boolean = false,
    width: Dp = 136.dp,
    height: Dp = 204.dp
) {
    val movieDescription = buildString {
        append(movie.name)
        movie.year?.takeIf { it.isNotBlank() }?.let {
            append(". ")
            append(it)
        }
        if (movie.isFavorite && !isLocked) {
            append(". ")
            append(stringResource(R.string.a11y_favorite))
        }
    }
    val ambientBackdrop = com.streamvault.app.ui.components.shell.LocalAmbientBackdrop.current
    var captionFocused by remember { mutableStateOf(false) }
    // beOUT 2: the name and "year · ★ rating" sit under the poster, always visible
    PosterWithCaption(
        poster = {
            FocusableCard(
                onClick = onClick,
                onLongClick = onLongClick,
                modifier = modifier.onFocusChanged {
                    captionFocused = it.hasFocus
                    if (it.hasFocus && !isLocked) ambientBackdrop?.show(movie.backdropUrl ?: movie.posterUrl, "card")
                },
                width = width,
                height = height,
                isReorderMode = isReorderMode,
                isDragging = isDragging,
                semanticsDescription = movieDescription,
                semanticsStateDescription = if (isLocked) stringResource(R.string.a11y_locked) else null
            ) { cardFocused ->
                if (!isLocked) {
                    MoviePosterCard(
                        movie = movie,
                        modifier = Modifier.fillMaxSize(),
                        showTitle = false
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        StatusPill(
                            label = if (isLocked) stringResource(R.string.home_locked_short) else stringResource(R.string.badge_movie),
                            containerColor = SurfaceHighlight,
                            cornerRadius = 4.dp,
                            horizontalPadding = 6.dp,
                            verticalPadding = 2.dp
                        )
                    }
                }

                if (watchProgress > 0f && !isLocked) {
                    LinearProgressIndicator(
                        progress = { watchProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp),
                        color = Primary,
                        trackColor = Color.Transparent
                    )
                }

                if (!isLocked) {
                    if (movie.isFavorite) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                                .padding(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = AccentAmber,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        },
        caption = {
            PosterCaption(
                title = movie.name,
                meta = if (isLocked) null else (movie.year?.takeIf { it.isNotBlank() } ?: movie.releaseDate?.take(4)),
                rating = if (isLocked) 0f else movie.rating,
                focused = captionFocused
            )
        }
    )
}

@Composable
fun SeriesCard(
    series: Series,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isLocked: Boolean = false,
    watchProgress: Float = 0f,
    subtitle: String? = null,
    isReorderMode: Boolean = false,
    isDragging: Boolean = false,
    width: Dp = 136.dp,
    height: Dp = 204.dp
) {
    val seriesDescription = buildString {
        append(series.name)
        subtitle?.takeIf { it.isNotBlank() }?.let {
            append(". ")
            append(it)
        } ?: series.genre?.takeIf { it.isNotBlank() }?.let {
            append(". ")
            append(it)
        }
        if (series.isFavorite && !isLocked) {
            append(". ")
            append(stringResource(R.string.a11y_favorite))
        }
    }
    val ambientBackdrop = com.streamvault.app.ui.components.shell.LocalAmbientBackdrop.current
    var captionFocused by remember { mutableStateOf(false) }
    // beOUT 2: the name and "year · ★ rating" sit under the poster, always visible
    PosterWithCaption(
        poster = {
            FocusableCard(
                onClick = onClick,
                onLongClick = onLongClick,
                modifier = modifier.onFocusChanged {
                    captionFocused = it.hasFocus
                    if (it.hasFocus && !isLocked) ambientBackdrop?.show(series.backdropUrl ?: series.posterUrl, "card")
                },
                width = width,
                height = height,
                isReorderMode = isReorderMode,
                isDragging = isDragging,
                semanticsDescription = seriesDescription,
                semanticsStateDescription = if (isLocked) stringResource(R.string.a11y_locked) else null
            ) { cardFocused ->
                if (!isLocked) {
                    SeriesPosterCard(
                        series = series,
                        modifier = Modifier.fillMaxSize(),
                        showTitle = false
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        StatusPill(
                            label = if (isLocked) stringResource(R.string.home_locked_short) else stringResource(R.string.badge_series),
                            containerColor = SurfaceHighlight,
                            cornerRadius = 4.dp,
                            horizontalPadding = 6.dp,
                            verticalPadding = 2.dp
                        )
                    }
                }

                if (watchProgress > 0f && !isLocked) {
                    LinearProgressIndicator(
                        progress = { watchProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp),
                        color = Primary,
                        trackColor = Color.Transparent
                    )
                }

                if (!isLocked && com.streamvault.app.beout.NewEpisodes.isNew(series.id, series.lastModified)) {
                    // beOUT 1.9: an episode was added since the viewer last opened this series
                    Text(
                        text = stringResource(R.string.beout_badge_new),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = com.streamvault.app.ui.design.AppColors.Canvas,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(com.streamvault.app.ui.design.AppColors.BrandFuchsia, com.streamvault.app.ui.design.BeoutShapes.Small)
                            .padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }

                if (!isLocked) {
                    if (series.isFavorite) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                                .padding(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = AccentAmber,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        },
        caption = {
            PosterCaption(
                title = series.name,
                meta = if (isLocked) null else (subtitle?.takeIf { it.isNotBlank() } ?: series.releaseDate?.take(4)),
                rating = if (isLocked) 0f else series.rating,
                focused = captionFocused
            )
        }
    )
}


/** beOUT 2: lays the caption under the poster with exactly the poster's width (rows and grids alike). */
@Composable
private fun PosterWithCaption(poster: @Composable () -> Unit, caption: @Composable () -> Unit) {
    androidx.compose.ui.layout.Layout(contents = listOf(poster, caption)) { (posterMeasurables, captionMeasurables), constraints ->
        val posterPlaceable = posterMeasurables.first().measure(constraints.copy(minHeight = 0))
        val captionConstraints = androidx.compose.ui.unit.Constraints(minWidth = posterPlaceable.width, maxWidth = posterPlaceable.width)
        val captionPlaceables = captionMeasurables.map { it.measure(captionConstraints) }
        val height = posterPlaceable.height + captionPlaceables.sumOf { it.height }
        layout(posterPlaceable.width, height) {
            posterPlaceable.placeRelative(0, 0)
            var y = posterPlaceable.height
            captionPlaceables.forEach { placeable ->
                placeable.placeRelative(0, y)
                y += placeable.height
            }
        }
    }
}

@Composable
private fun PosterCaption(title: String, meta: String?, rating: Float, focused: Boolean) {
    Column(modifier = Modifier.padding(top = 10.dp, start = 2.dp, end = 2.dp)) {
        Text(
            text = com.streamvault.app.tmdb.TitleText.display(title),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = if (focused) Color.White else com.streamvault.app.ui.design.AppColors.TextPrimary.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
        if (!meta.isNullOrBlank() || rating > 0f) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!meta.isNullOrBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = com.streamvault.app.ui.design.AppColors.TextTertiary,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                if (rating > 0f) {
                    Text(
                        text = formatVodRatingLabel(rating),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = com.streamvault.app.ui.design.AppColors.Gold
                    )
                }
            }
        }
    }
}
