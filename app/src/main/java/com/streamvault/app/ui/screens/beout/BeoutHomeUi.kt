package com.streamvault.app.ui.screens.beout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.interaction.TvClickableSurface
import kotlinx.coroutines.delay
import java.util.Locale

/** Text of a home row (keys from [BeoutHomeViewModel]). */
@Composable
fun beoutRowTitle(row: BeoutRow): String = when (row.titleKey) {
    "top_country" -> stringResource(R.string.beout_row_top_country, row.arg)
    "my_list" -> stringResource(R.string.beout_row_my_list)
    "new_week" -> stringResource(R.string.beout_row_new_week)
    "top_movies_today" -> stringResource(R.string.beout_row_top_movies_today)
    "top_series_today" -> stringResource(R.string.beout_row_top_series_today)
    "because" -> stringResource(R.string.beout_row_because, row.arg)
    "top_rated_movies" -> stringResource(R.string.beout_row_top_rated_movies)
    "top_rated_tv" -> stringResource(R.string.beout_row_top_rated_tv)
    "now_playing" -> stringResource(R.string.beout_row_now_playing)
    "genre_action" -> stringResource(R.string.beout_genre_action)
    "genre_comedy" -> stringResource(R.string.beout_genre_comedy)
    "genre_drama" -> stringResource(R.string.beout_genre_drama)
    "genre_horror" -> stringResource(R.string.beout_genre_horror)
    "genre_animation" -> stringResource(R.string.beout_genre_animation)
    "genre_romance" -> stringResource(R.string.beout_genre_romance)
    else -> row.titleKey
}

fun ratingText(v: Double): String = String.format(Locale.US, "%.1f", v)

/** Section heading of the home, like the web player's rails. */
@Composable
fun BeoutRailTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = AppColors.TextPrimary,
        modifier = modifier.padding(start = 28.dp, end = 28.dp, top = 22.dp, bottom = 10.dp)
    )
}

/**
 * The hero: the web player's slide show. A slide changes every 8 seconds (not while it has the focus);
 * Left and Right move between slides, OK opens the title.
 */
@Composable
fun BeoutHero(entries: List<BeoutEntry>, onOpen: (BeoutEntry) -> Unit, modifier: Modifier = Modifier) {
    if (entries.isEmpty()) return
    var index by remember(entries) { mutableIntStateOf(0) }
    var focused by remember { mutableStateOf(false) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    LaunchedEffect(entries, focused) {
        if (focused) return@LaunchedEffect
        while (true) {
            delay(8000)
            index = (index + 1) % entries.size
        }
    }
    val e = entries[index.coerceIn(0, entries.size - 1)]
    TvClickableSurface(
        onClick = { onOpen(e) },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(400.dp)
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent { ev ->
                if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val next = if (rtl) Key.DirectionLeft else Key.DirectionRight
                val prev = if (rtl) Key.DirectionRight else Key.DirectionLeft
                when (ev.key) {
                    next -> { index = (index + 1) % entries.size; true }
                    prev -> { index = (index - 1 + entries.size) % entries.size; true }
                    else -> false
                }
            },
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(26.dp)),
        colors = ClickableSurfaceDefaults.colors(containerColor = AppColors.SurfaceElevated, focusedContainerColor = AppColors.SurfaceElevated),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, AppColors.GlassLine), shape = RoundedCornerShape(26.dp)),
            focusedBorder = Border(BorderStroke(3.dp, AppColors.Brand), shape = RoundedCornerShape(26.dp))
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f)
    ) {
        Box(Modifier.fillMaxSize()) {
            AsyncImage(
                model = e.backdrop ?: e.poster,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.horizontalGradient(
                        if (rtl) listOf(Color.Transparent, AppColors.Canvas.copy(alpha = 0.85f), AppColors.Canvas)
                        else listOf(AppColors.Canvas, AppColors.Canvas.copy(alpha = 0.85f), Color.Transparent)
                    )
                )
            )
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.6f to Color.Transparent, 1f to AppColors.Canvas)))
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.55f)
                    .padding(horizontal = 40.dp, vertical = 30.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                e.rank?.let {
                    Text(
                        text = stringResource(R.string.beout_hero_trending_rank, it),
                        style = MaterialTheme.typography.titleSmall,
                        color = AppColors.BrandStrong
                    )
                }
                Text(
                    text = e.title,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = listOfNotNull(e.year, e.rating.takeIf { it > 0 }?.let { "★ " + ratingText(it) }).joinToString("  ·  ")
                if (meta.isNotBlank()) Text(meta, style = MaterialTheme.typography.titleSmall, color = AppColors.TextSecondary)
                if (e.overview.isNotBlank()) {
                    Text(
                        text = e.overview,
                        style = MaterialTheme.typography.bodyLarge,
                        color = AppColors.TextSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Pill(stringResource(R.string.beout_hero_details), light = true)
                }
            }
            // slide dots
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                entries.indices.forEach { i ->
                    Box(
                        Modifier
                            .size(width = if (i == index) 22.dp else 8.dp, height = 8.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (i == index) AppColors.Brand else Color.White.copy(alpha = 0.35f))
                    )
                }
            }
        }
    }
}

@Composable
private fun Pill(text: String, light: Boolean) {
    Box(
        Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(if (light) AppColors.Focus else AppColors.Glass)
            .padding(horizontal = 22.dp, vertical = 10.dp)
    ) {
        Text(text, style = MaterialTheme.typography.titleSmall, color = if (light) AppColors.Canvas else AppColors.TextPrimary)
    }
}

/** A rail of poster cards; ranked rails show the big 1 to 10 numbers of the web player's Top 10. */
@Composable
fun BeoutRail(title: String, entries: List<BeoutEntry>, ranked: Boolean, onOpen: (BeoutEntry) -> Unit) {
    if (entries.isEmpty()) return
    Column(Modifier.fillMaxWidth()) {
        BeoutRailTitle(title)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(if (ranked) 6.dp else 16.dp)
        ) {
            items(entries, key = { it.key }) { e ->
                if (ranked && e.rank != null) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = e.rank.toString(),
                            fontSize = 96.sp,
                            fontWeight = FontWeight.Black,
                            color = AppColors.Brand.copy(alpha = 0.85f),
                            modifier = Modifier.padding(end = 2.dp)
                        )
                        BeoutPosterCard(e, onOpen)
                    }
                } else {
                    BeoutPosterCard(e, onOpen)
                }
            }
        }
    }
}

@Composable
fun BeoutPosterCard(e: BeoutEntry, onOpen: (BeoutEntry) -> Unit) {
    Column(Modifier.width(150.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TvClickableSurface(
            onClick = { onOpen(e) },
            modifier = Modifier.size(width = 150.dp, height = 225.dp),
            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(16.dp)),
            colors = ClickableSurfaceDefaults.colors(containerColor = AppColors.SurfaceElevated, focusedContainerColor = AppColors.SurfaceElevated),
            border = ClickableSurfaceDefaults.border(
                border = Border(BorderStroke(1.dp, AppColors.GlassLine), shape = RoundedCornerShape(16.dp)),
                focusedBorder = Border(BorderStroke(3.dp, AppColors.Brand), shape = RoundedCornerShape(16.dp))
            ),
            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.07f)
        ) {
            Box(Modifier.fillMaxSize()) {
                AsyncImage(
                    model = e.poster,
                    contentDescription = e.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (e.rating > 0) {
                    Text(
                        text = "★ " + ratingText(e.rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFFC766),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                if (!e.available) {
                    Text(
                        text = stringResource(R.string.beout_not_in_subscription),
                        style = MaterialTheme.typography.labelSmall,
                        color = AppColors.TextPrimary,
                        maxLines = 2,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
        Text(
            text = e.title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (e.available) AppColors.TextPrimary else AppColors.TextTertiary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** The platforms rail: one tile per platform the subscription has groups of. */
@Composable
fun BeoutPlatformsRail(tiles: List<BeoutPlatformTile>, onOpen: (BeoutPlatformTile) -> Unit) {
    if (tiles.isEmpty()) return
    Column(Modifier.fillMaxWidth()) {
        BeoutRailTitle(stringResource(R.string.beout_row_platforms))
        LazyRow(contentPadding = PaddingValues(horizontal = 28.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(tiles, key = { it.platform.id }) { tile ->
                TvClickableSurface(
                    onClick = { onOpen(tile) },
                    modifier = Modifier.size(width = 220.dp, height = 110.dp),
                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(18.dp)),
                    colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xF2F5F2FB), focusedContainerColor = Color.White),
                    border = ClickableSurfaceDefaults.border(
                        focusedBorder = Border(BorderStroke(3.dp, AppColors.Brand), shape = RoundedCornerShape(18.dp))
                    ),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f)
                ) {
                    Box(Modifier.fillMaxSize().padding(18.dp), contentAlignment = Alignment.Center) {
                        val logo = tile.platform.logo
                        if (logo != null) {
                            Image(
                                painter = painterResource(logo),
                                contentDescription = tile.platform.displayName(),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(tile.platform.displayName(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AppColors.Canvas)
                        }
                    }
                }
            }
        }
    }
}

/** Space at the end of the home list. */
@Composable
fun BeoutBottomSpace() = Spacer(Modifier.height(32.dp))
