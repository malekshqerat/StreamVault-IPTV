package com.streamvault.app.ui.components.shell

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import com.streamvault.domain.util.isPlaybackComplete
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.ui.components.ChannelLogoBadge
import com.streamvault.app.ui.components.rememberCrossfadeImageModel
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.design.AppMotion
import com.streamvault.app.ui.design.FocusSpec
import com.streamvault.app.ui.interaction.mouseClickable
import com.streamvault.app.ui.interaction.rememberTvInteractionSounds
import com.streamvault.domain.model.Channel
import com.streamvault.domain.model.Episode
import com.streamvault.domain.model.Movie
import com.streamvault.domain.model.Series

private object LiveChannelRowTicker {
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
fun LiveChannelRowCard(
    channel: Channel,
    sourceBadgeLabel: String? = null,
    modifier: Modifier = Modifier,
    rowHeight: Dp = 68.dp,
    focused: Boolean = false
) {
    if (rowHeight <= 48.dp) {
        CompactLiveChannelRow(channel = channel, modifier = modifier, rowHeight = rowHeight, focused = focused)
        return
    }
    // beOUT Cinema (TiviMate style): the focused channel turns white with dark text
    val nameColor = if (focused) AppColors.Canvas else AppColors.TextPrimary
    val subColor = if (focused) Color(0xFF57536A) else AppColors.TextSecondary
    val isUltraCompact = rowHeight <= 60.dp
    val isDense = rowHeight <= 56.dp
    val contentPadding = if (isUltraCompact) 5.dp else 6.dp
    val horizontalPadding = if (isUltraCompact) 8.dp else 10.dp
    val logoWidth = if (isDense) 42.dp else if (isUltraCompact) 46.dp else 52.dp
    val logoPadding = if (isDense) 5.dp else if (isUltraCompact) 6.dp else 8.dp
    val contentSpacing = if (isUltraCompact) 8.dp else 10.dp
    val badgeSpacing = if (isUltraCompact) 3.dp else 4.dp
    val nowMs by LiveChannelRowTicker.nowMs.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .clip(com.streamvault.app.ui.design.BeoutShapes.Card)
            .background(if (focused) AppColors.Focus else AppColors.Glass)
            .fillMaxWidth()
            .height(rowHeight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = contentPadding),
            horizontalArrangement = Arrangement.spacedBy(contentSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = channel.number.takeIf { it > 0 }?.toString() ?: "",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = if (focused) AppColors.BrandViolet else AppColors.TextTertiary,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                maxLines = 1,
                modifier = Modifier.width(40.dp)
            )
            Box(
                modifier = Modifier
                    .width(logoWidth)
                    .fillMaxHeight()
                    .clip(com.streamvault.app.ui.design.BeoutShapes.Card)
            ) {
                ChannelLogoBadge(
                    channelName = channel.name,
                    logoUrl = channel.logoUrl,
                    backgroundColor = AppColors.SurfaceEmphasis,
                    contentPadding = PaddingValues(logoPadding),
                    textStyle = MaterialTheme.typography.titleLarge,
                    textColor = AppColors.TextSecondary,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (!isDense) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(badgeSpacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = stringResource(R.string.card_live_badge), containerColor = AppColors.Live)
                        sourceBadgeLabel?.takeIf { it.isNotBlank() }?.let { label ->
                            StatusPill(
                                label = label,
                                containerColor = AppColors.SurfaceEmphasis,
                                contentColor = AppColors.TextPrimary
                            )
                        }
                        if (channel.isFavorite) {
                            StatusPill(label = stringResource(R.string.badge_saved), containerColor = AppColors.Warning, contentColor = Color.Black)
                        }
                        if (channel.catchUpSupported) {
                            StatusPill(label = stringResource(R.string.badge_catch_up), containerColor = AppColors.Brand)
                        }
                    }
                }
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = nameColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val program = channel.currentProgram
                if (program != null) {
                    Text(
                        text = program.title,
                        style = if (isDense) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val totalDuration = (program.endTime - program.startTime).coerceAtLeast(1L)
                    val elapsed = (nowMs - program.startTime).coerceAtLeast(0L)
                    LinearProgressIndicator(
                        progress = { (elapsed.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(com.streamvault.app.ui.design.BeoutShapes.Button),
                        color = AppColors.Brand,
                        trackColor = if (focused) AppColors.Canvas.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.12f)
                    )
                } else {
                    Text(
                        text = stringResource(R.string.label_no_schedule),
                        style = if (isDense) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
                        color = AppColors.TextTertiary
                    )
                }
            }
        }
    }
}

@Composable
fun LiveChannelRowSurface(
    channel: Channel,
    onClick: () -> Unit,
    sourceBadgeLabel: String? = null,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isLocked: Boolean = false,
    isReorderMode: Boolean = false,
    isDragging: Boolean = false,
    rowHeight: Dp = 68.dp
) {
    var isFocused by remember { mutableStateOf(false) }
    val sounds = rememberTvInteractionSounds()
    val focusRequester = remember { FocusRequester() }
    val favoriteLabel = stringResource(R.string.a11y_favorite)
    val catchUpLabel = stringResource(R.string.a11y_catch_up_available)
    val lockedLabel = stringResource(R.string.a11y_locked)
    val channelDescription = buildString {
        append(
            channel.number.takeIf { it > 0 }?.let {
                stringResource(R.string.a11y_channel_with_number, it, channel.name)
            } ?: channel.name
        )
        channel.currentProgram?.title?.takeIf { it.isNotBlank() }?.let {
            append(". ")
            append(stringResource(R.string.a11y_now_playing, it))
        }
        if (channel.isFavorite) {
            append(". ")
            append(favoriteLabel)
        }
        if (channel.catchUpSupported) {
            append(". ")
            append(catchUpLabel)
        }
    }
    val scale by animateFloatAsState(
        targetValue = if (isDragging) FocusSpec.FocusedScale else 1f,
        animationSpec = AppMotion.FocusSpec,
        label = "liveRowScale"
    )

    Surface(
        onClick = {
            sounds.playSelect()
            onClick()
        },
        onLongClick = onLongClick,
        modifier = modifier
            .focusRequester(focusRequester)
            .fillMaxWidth()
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
                contentDescription = channelDescription
                if (isLocked) {
                    stateDescription = lockedLabel
                }
            }
            .onFocusChanged {
                if (it.isFocused && !isFocused) {
                    sounds.playNavigate()
                }
                isFocused = it.isFocused
            },
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Small),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = Color.Transparent
        ),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(
                    width = if (isDragging) 4.dp else 2.dp,
                    brush = if (isDragging) androidx.compose.ui.graphics.SolidColor(AppColors.Warning) else AppColors.FocusRing
                ),
                shape = com.streamvault.app.ui.design.BeoutShapes.Small
            )
        ),
        glow = ClickableSurfaceDefaults.glow(
            focusedGlow = androidx.tv.material3.Glow(elevationColor = AppColors.Brand.copy(alpha = 0.45f), elevation = 12.dp)
        )
    ) {
        Box {
            LiveChannelRowCard(
                channel = channel,
                sourceBadgeLabel = sourceBadgeLabel,
                modifier = Modifier.fillMaxWidth(),
                rowHeight = rowHeight,
                focused = isFocused
            )
            if (isLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppColors.HeroBottom.copy(alpha = 0.82f)),
                    contentAlignment = Alignment.Center
                ) {
                    StatusPill(
                        label = stringResource(R.string.home_locked_short),
                        containerColor = AppColors.SurfaceEmphasis,
                        contentColor = AppColors.TextPrimary
                    )
                }
            }
            if (isReorderMode && isDragging) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    StatusPill(
                        label = stringResource(R.string.badge_moving),
                        containerColor = AppColors.Warning,
                        contentColor = Color.Black
                    )
                }
            }
            if (!isLocked && !isReorderMode && channel.isFavorite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .background(Color.Black.copy(alpha = 0.55f), com.streamvault.app.ui.design.BeoutShapes.Small)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = AppColors.Warning,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MoviePosterCard(movie: Movie, modifier: Modifier = Modifier, showTitle: Boolean = true) {
    PosterCard(
        showTitle = showTitle,
        imageUrl = movie.posterUrl,
        // beOUT Streams: without the provider's language tag ("IR - ")
        title = com.streamvault.app.tmdb.TitleText.display(movie.name),
        subtitle = movie.year,
        modifier = modifier
    )
}

@Composable
fun SeriesPosterCard(series: Series, modifier: Modifier = Modifier, showTitle: Boolean = true) {
    PosterCard(
        showTitle = showTitle,
        imageUrl = series.posterUrl,
        title = com.streamvault.app.tmdb.TitleText.display(series.name),
        subtitle = series.releaseDate ?: series.genre,
        modifier = modifier
    )
}

@Composable
fun EpisodeRowCard(episode: Episode, modifier: Modifier = Modifier) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val previewWidth = if (screenWidth < 700.dp) 124.dp else 164.dp
    val durationMs = episode.durationSeconds.toLong() * 1000L
    val showProgress = episode.watchProgress > 5000L && durationMs > 0L &&
        !isPlaybackComplete(episode.watchProgress, durationMs)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(com.streamvault.app.ui.design.BeoutShapes.Card)
            .background(AppColors.SurfaceElevated)
            .padding(16.dp)
    ) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(previewWidth)
                        .aspectRatio(16f / 9f)
                        .clip(com.streamvault.app.ui.design.BeoutShapes.Card)
                        .background(AppColors.SurfaceEmphasis),
                    contentAlignment = Alignment.Center
                ) {
                    // Fallback label always visible; covered by AsyncImage on successful load
                    Text(
                        text = stringResource(R.string.label_episode, episode.episodeNumber),
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.TextSecondary
                    )
                    if (!episode.coverUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = episode.coverUrl,
                            contentDescription = episode.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = episode.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ContentMetadataStrip(
                        values = listOf(stringResource(R.string.label_episode_full, episode.episodeNumber), episode.duration ?: "")
                    )
                    episode.plot?.takeIf { it.isNotBlank() }?.let { plot ->
                        Text(
                            text = plot,
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (showProgress) {
                LinearProgressIndicator(
                    progress = { (episode.watchProgress.toFloat() / durationMs).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(3.dp),
                    color = AppColors.Brand,
                    trackColor = AppColors.SurfaceEmphasis
                )
            }
        }
    }
}

@Composable
private fun PosterCard(
    imageUrl: String?,
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    showTitle: Boolean = true
) {
    val posterShape = com.streamvault.app.ui.design.BeoutShapes.Card
    var imageLoaded by remember(imageUrl) { mutableStateOf(false) }
    var imageFailed by remember(imageUrl) { mutableStateOf(false) }
    val showFallback = imageUrl.isNullOrBlank() || imageFailed || !imageLoaded

    Box(
        modifier = modifier
            .clip(posterShape)
            .background(AppColors.SurfaceEmphasis)
    ) {
        // Fallback letter: only shown while no URL, still loading, or load failed
        if (showFallback) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = AppColors.TextSecondary
                )
            }
        }
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = rememberCrossfadeImageModel(imageUrl),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(posterShape),
                contentScale = ContentScale.Fit,
                onSuccess = { imageLoaded = true },
                onError = { imageFailed = true }
            )
        }

        // beOUT: the poster stays clean; its name shows only on the card you stand on (and when there is no picture)
        if (showTitle || showFallback) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.52f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, AppColors.HeroBottom)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = AppColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                subtitle?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = AppColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}


/** "4K", "FHD", "HD" or "SD" read from a channel name, for the small quality badge. */
internal fun channelQualityLabel(name: String): String? {
    val n = name.uppercase()
    return when {
        Regex("""\b(8K|4K|UHD|2160P?)\b""").containsMatchIn(n) -> "4K"
        Regex("""\b(FHD|FULL ?HD|1080P?)\b""").containsMatchIn(n) -> "FHD"
        Regex("""\b(HD|720P?)\b""").containsMatchIn(n) -> "HD"
        Regex("""\bSD\b""").containsMatchIn(n) -> "SD"
        else -> null
    }
}

/**
 * beOUT Signature compact channel row (about 40-44 high): number, small logo, name and the programme now on one
 * line, a quality badge, and a thin ribbon progress line. About twice as many channels fit on the screen.
 */
@Composable
private fun CompactLiveChannelRow(
    channel: Channel,
    modifier: Modifier,
    rowHeight: Dp,
    focused: Boolean
) {
    val nowMs by LiveChannelRowTicker.nowMs.collectAsStateWithLifecycle()
    val quality = remember(channel.name) { channelQualityLabel(channel.name) }
    val program = channel.currentProgram
    Box(
        modifier = modifier
            .clip(com.streamvault.app.ui.design.BeoutShapes.Small)
            .background(if (focused) AppColors.Focus else AppColors.Glass)
            .fillMaxWidth()
            .height(rowHeight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = channel.number.takeIf { it > 0 }?.toString() ?: "",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = if (focused) AppColors.BrandViolet else AppColors.TextTertiary,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                maxLines = 1,
                modifier = Modifier.width(36.dp)
            )
            ChannelLogoBadge(
                channelName = channel.name,
                logoUrl = channel.logoUrl,
                backgroundColor = if (focused) Color(0xFFEDE7FB) else AppColors.SurfaceElevated,
                contentPadding = PaddingValues(3.dp),
                textStyle = MaterialTheme.typography.labelSmall,
                textColor = if (focused) AppColors.Canvas else AppColors.TextSecondary,
                modifier = Modifier
                    .size(width = 34.dp, height = 28.dp)
                    .clip(com.streamvault.app.ui.design.BeoutShapes.Small)
            )
            Text(
                text = channel.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = if (focused) AppColors.Canvas else AppColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.45f)
            )
            Text(
                text = program?.title.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = if (focused) Color(0xFF5A5276) else AppColors.TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.55f)
            )
            if (quality != null) {
                val gold = quality == "4K"
                Text(
                    text = quality,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = if (gold) (if (focused) Color(0xFFA86A00) else AppColors.Gold) else if (focused) Color(0xFF5A5276) else AppColors.TextTertiary,
                    modifier = Modifier
                        .border(1.dp, if (gold) AppColors.Gold else AppColors.GlassLine)
                        .padding(horizontal = 4.dp)
                )
            }
        }
        if (program != null && program.endTime > program.startTime) {
            val progress = ((nowMs - program.startTime).toFloat() / (program.endTime - program.startTime)).coerceIn(0f, 1f)
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(if (focused) AppColors.Canvas.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.08f))
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .background(AppColors.Ribbon)
                )
            }
        }
    }
}
