package com.streamvault.app.ui.screens.beout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.ui.components.shell.AmbientBackdrop
import com.streamvault.app.ui.components.shell.AmbientBackdropLayer
import com.streamvault.core.ui.design.AppColors
import com.streamvault.core.ui.interaction.TvClickableSurface
import com.streamvault.domain.model.Episode

/**
 * beOUT Cinema details page frame: the title's picture fills the screen, the page scrolls over it.
 * Used by the film page, the series page and the TMDB title page, so they all look the same.
 */
@Composable
fun BeoutDetailFrame(
    backdropUrl: String?,
    content: LazyListScope.() -> Unit
) {
    val backdrop = remember { AmbientBackdrop() }
    LaunchedEffect(backdropUrl) { backdrop.show(backdropUrl, "detail") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Canvas)
    ) {
        AmbientBackdropLayer(state = backdrop)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 56.dp, end = 40.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            content()
        }
    }
}

/** The top part of a details page; its height follows the screen so the actions are always visible. */
@Composable
fun BeoutDetailHero(
    label: String,
    title: String,
    rating: Float,
    meta: List<String>,
    overview: String?,
    modifier: Modifier = Modifier,
    logoUrl: String? = null,
    extra: @Composable ColumnScope.() -> Unit = {},
    actions: @Composable () -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height((screenHeight * 0.80f).coerceAtLeast(300f).dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.62f)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.streamvault.app.ui.components.shell.RibbonMark(height = 16.dp)
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.BrandStrong
                )
            }
            BeoutTitleArt(title = title, logoUrl = logoUrl)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                if (rating > 0f) {
                    Text(
                        text = "★ " + ratingText(rating.toDouble()),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = com.streamvault.app.ui.design.BeoutColors.Gold
                    )
                }
                meta.filter { it.isNotBlank() }.take(4).forEach {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.titleSmall,
                        color = AppColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            extra()
            if (!overview.isNullOrBlank()) {
                Text(
                    text = overview,
                    style = MaterialTheme.typography.bodyLarge,
                    color = AppColors.TextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                actions()
            }
        }
    }
}

/** beOUT Cinema button: a pill. The main one is white; every focused one turns white with a violet glow. */
@Composable
fun BeoutPill(
    text: String,
    main: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = com.streamvault.app.ui.design.BeoutShapes.Button
    TvClickableSurface(
        onClick = onClick,
        modifier = modifier.onFocusChanged { focused = it.isFocused },
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (main) AppColors.Focus else com.streamvault.app.ui.design.BeoutColors.Glass,
            focusedContainerColor = AppColors.Focus,
            contentColor = if (main) AppColors.Canvas else AppColors.TextPrimary,
            focusedContentColor = AppColors.Canvas
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, if (main) Color.Transparent else com.streamvault.app.ui.design.BeoutColors.GlassLine), shape = shape),
            focusedBorder = Border(BorderStroke(3.dp, com.streamvault.app.ui.design.BeoutColors.FocusRing), shape = shape)
        ),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow(elevationColor = AppColors.Brand.copy(alpha = 0.55f), elevation = 14.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (main) FontWeight.Bold else FontWeight.SemiBold,
            color = if (main || focused) AppColors.Canvas else AppColors.TextPrimary,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
        )
    }
}

/** Season / filter chip: violet when chosen, white when focused. */
@Composable
fun BeoutChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = com.streamvault.app.ui.design.BeoutShapes.Button
    TvClickableSurface(
        onClick = onClick,
        modifier = modifier.onFocusChanged { focused = it.isFocused },
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) AppColors.Brand else Color.Transparent,
            focusedContainerColor = AppColors.Focus
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, if (selected) Color.Transparent else com.streamvault.app.ui.design.BeoutColors.GlassLine), shape = shape)
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (focused || selected) AppColors.Canvas else AppColors.TextSecondary,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
        )
    }
}

@Composable
fun BeoutSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        color = AppColors.TextPrimary,
        modifier = modifier
    )
}

/** Episode card: a wide picture with the episode number, the length and how much you watched. */
@Composable
fun BeoutEpisodeCard(
    episode: Episode,
    fallbackImage: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val shape = com.streamvault.app.ui.design.BeoutShapes.Card
    val total = episode.durationSeconds * 1000L
    val progress = if (total > 0 && episode.watchProgress > 0) (episode.watchProgress.toFloat() / total).coerceIn(0f, 1f) else 0f
    Column(modifier.width(250.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TvClickableSurface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .onFocusChanged { focused = it.isFocused },
            shape = ClickableSurfaceDefaults.shape(shape),
            colors = ClickableSurfaceDefaults.colors(containerColor = AppColors.SurfaceElevated, focusedContainerColor = AppColors.SurfaceElevated),
            border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(3.dp, com.streamvault.app.ui.design.BeoutColors.FocusRing), shape = shape)),
            glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow(elevationColor = AppColors.Brand.copy(alpha = 0.6f), elevation = 16.dp)),
            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f)
        ) {
            Box(Modifier.fillMaxSize()) {
                AsyncImage(
                    model = episode.coverUrl ?: fallbackImage,
                    contentDescription = episode.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "E" + episode.episodeNumber,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(com.streamvault.app.ui.design.BeoutShapes.Small)
                        .background(AppColors.Canvas.copy(alpha = 0.7f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                (beoutLength(episode.durationSeconds) ?: episode.duration?.takeIf { it.isNotBlank() })?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = AppColors.TextPrimary,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(com.streamvault.app.ui.design.BeoutShapes.Small)
                            .background(AppColors.Canvas.copy(alpha = 0.7f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                // beOUT 2: no light sweep
                if (progress > 0f) {
                    Box(
                        Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .background(AppColors.Brand)
                        )
                    }
                }
            }
        }
        Text(
            text = episode.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (focused) AppColors.TextPrimary else AppColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        episode.plot?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextTertiary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * The big heading of a title: its TMDB logo when there is one (like Netflix), otherwise the name in large type.
 * If the logo cannot be loaded, the name is shown instead.
 */
@Composable
fun BeoutTitleArt(
    title: String,
    logoUrl: String?,
    modifier: Modifier = Modifier,
    fontSize: Int = 42
) {
    var failed by remember(logoUrl) { mutableStateOf(false) }
    if (logoUrl != null && !failed) {
        AsyncImage(
            model = logoUrl,
            contentDescription = title,
            contentScale = ContentScale.Fit,
            alignment = Alignment.CenterStart,
            onError = { failed = true },
            modifier = modifier
                .heightIn(max = (fontSize * 2.6f).dp)
                .widthIn(max = 440.dp)
        )
    } else {
        Text(
            text = title,
            fontFamily = com.streamvault.app.ui.design.KufiFamily,
            fontSize = fontSize.sp,
            lineHeight = (fontSize + 6).sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
    }
}

/** "2h 39m" / "45m" from seconds, in the app language; null when unknown. */
@Composable
fun beoutLength(seconds: Int): String? {
    if (seconds <= 0) return null
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    return if (h > 0) androidx.compose.ui.res.stringResource(com.streamvault.app.R.string.beout_length_hm, h, m)
    else androidx.compose.ui.res.stringResource(com.streamvault.app.R.string.beout_minutes, m.coerceAtLeast(1))
}

/** Small spacer used between the hero and the first section. */
@Composable
fun BeoutGap(height: Int = 4) {
    Box(Modifier.size(width = 1.dp, height = height.dp))
}
