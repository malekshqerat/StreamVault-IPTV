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
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.tv.material3.Glow
import com.streamvault.app.ui.components.shell.LocalAmbientBackdrop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import com.streamvault.app.tmdb.TmdbArt
import com.streamvault.app.tmdb.TmdbClient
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
import com.streamvault.core.ui.design.AppColors
import com.streamvault.core.ui.interaction.TvClickableSurface
import kotlinx.coroutines.delay
import java.util.Locale

/** Text of a home row (keys from [BeoutHomeViewModel]). */
@Composable
fun beoutRowTitle(row: BeoutRow): String = when (row.titleKey) {
    "top_country" -> stringResource(R.string.beout_row_top_country, row.arg)
    "my_list" -> stringResource(R.string.beout_row_my_list)
    "new_episodes" -> stringResource(R.string.beout_row_new_episodes)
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
 * beOUT Cinema hero: no card, the title sits on the full-screen backdrop of the shell.
 * Its height follows the screen (fixes the cut hero on short windows such as PC emulators),
 * so the first row always peeks under it. A slide changes every 8 seconds while the hero has no focus;
 * Right shows the next slide, Left the previous one (Left on the first slide goes to the side rail).
 */
@Composable
fun BeoutHero(entries: List<BeoutEntry>, onOpen: (BeoutEntry) -> Unit, modifier: Modifier = Modifier) {
    if (entries.isEmpty()) return
    var index by remember(entries) { mutableIntStateOf(0) }
    var focused by remember { mutableStateOf(false) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val backdrop = LocalAmbientBackdrop.current
    val screenHeight = LocalConfiguration.current.screenHeightDp
    LaunchedEffect(entries, focused) {
        if (focused) return@LaunchedEffect
        while (true) {
            delay(8000)
            index = (index + 1) % entries.size
        }
    }
    val e = entries[index.coerceIn(0, entries.size - 1)]
    // TMDB logo and backdrop of the slide (also for titles that only come from the subscription)
    val art by produceState<TmdbArt?>(null, e.key) {
        value = runCatching {
            val t = e.tmdb
            when {
                t != null -> TmdbArt(t.id, t.backdrop, TmdbClient.logo(t.type, t.id))
                e.movie != null -> TmdbClient.art("movie", e.movie.name, e.movie.year?.take(4)?.toIntOrNull(), e.movie.tmdbId)
                e.series != null -> TmdbClient.art("tv", e.series.name, e.series.releaseDate?.take(4)?.toIntOrNull(), e.series.tmdbId)
                else -> null
            }
        }.getOrNull()
    }
    val slideBackdrop = art?.backdrop ?: e.backdrop ?: e.poster
    LaunchedEffect(slideBackdrop, focused) {
        if (backdrop != null && (focused || backdrop.owner != "card")) backdrop.show(slideBackdrop, "hero")
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height((screenHeight * 0.70f).coerceAtLeast(280f).dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.56f)
                .padding(start = 28.dp, end = 12.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            e.rank?.let {
                Text(
                    text = stringResource(R.string.beout_hero_trending_rank, it),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.BrandStrong,
                    modifier = Modifier
                        .clip(com.streamvault.app.ui.design.BeoutShapes.Small)
                        .background(AppColors.BrandMuted)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            BeoutTitleArt(title = e.title, logoUrl = art?.logo, fontSize = 44)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                if (e.rating > 0) Text("★ " + ratingText(e.rating), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = com.streamvault.app.ui.design.BeoutColors.Gold)
                e.year?.let { Text(it, style = MaterialTheme.typography.titleSmall, color = AppColors.TextSecondary) }
                if (!e.available) Text(stringResource(R.string.beout_not_in_subscription), style = MaterialTheme.typography.titleSmall, color = AppColors.TextTertiary)
            }
            if (e.overview.isNotBlank()) {
                Text(
                    text = e.overview,
                    style = MaterialTheme.typography.bodyLarge,
                    color = AppColors.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                TvClickableSurface(
                    onClick = { onOpen(e) },
                    modifier = Modifier
                        .onFocusChanged { focused = it.isFocused }
                        .onPreviewKeyEvent { ev ->
                            if (ev.type != KeyEventType.KeyDown || entries.size < 2) return@onPreviewKeyEvent false
                            val next = if (rtl) Key.DirectionLeft else Key.DirectionRight
                            val prev = if (rtl) Key.DirectionRight else Key.DirectionLeft
                            when (ev.key) {
                                next -> { index = (index + 1) % entries.size; true }
                                prev -> if (index == 0) false else { index -= 1; true }
                                else -> false
                            }
                        },
                    shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Button),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = AppColors.Focus,
                        focusedContainerColor = AppColors.Focus,
                        contentColor = AppColors.Canvas,
                        focusedContentColor = AppColors.Canvas
                    ),
                    border = ClickableSurfaceDefaults.border(
                        border = Border(BorderStroke(1.dp, com.streamvault.app.ui.design.BeoutColors.GlassLine), shape = com.streamvault.app.ui.design.BeoutShapes.Button),
                        focusedBorder = Border(BorderStroke(3.dp, com.streamvault.app.ui.design.BeoutColors.FocusRing), shape = com.streamvault.app.ui.design.BeoutShapes.Button)
                    ),
                    glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow(elevationColor = AppColors.Brand.copy(alpha = 0.6f), elevation = 14.dp)),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f)
                ) {
                    Text(
                        text = (if (e.available) "▶  " else "") + stringResource(R.string.beout_hero_details),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.Canvas,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp)
                    )
                }
                // slide dots
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    entries.indices.forEach { i ->
                        Box(
                            Modifier
                                .size(width = if (i == index) 24.dp else 6.dp, height = 6.dp)
                                .clip(com.streamvault.app.ui.design.BeoutShapes.Small)
                                .then(if (i == index) Modifier.background(com.streamvault.app.ui.design.BeoutColors.Ribbon) else Modifier.background(Color.White.copy(alpha = 0.35f)))
                        )
                    }
                }
            }
        }
    }
}

/** A rail of poster cards; ranked rails show big outlined 1 to 10 numbers behind the posters. */
@Composable
fun BeoutRail(title: String, entries: List<BeoutEntry>, ranked: Boolean, onOpen: (BeoutEntry) -> Unit) {
    if (entries.isEmpty()) return
    Column(Modifier.fillMaxWidth()) {
        BeoutRailTitle(title)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(if (ranked) 4.dp else 16.dp)
        ) {
            items(entries, key = { it.key }) { e ->
                if (ranked && e.rank != null) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = e.rank.toString(),
                            // beOUT Signature: outlined Kufi numbers in the logo ribbon colours
                            style = TextStyle(
                                fontFamily = com.streamvault.app.ui.design.KufiFamily,
                                fontSize = 120.sp,
                                lineHeight = 120.sp,
                                fontWeight = FontWeight.Bold,
                                brush = Brush.verticalGradient(listOf(AppColors.BrandStrong, com.streamvault.app.ui.design.BeoutColors.BrandViolet)),
                                drawStyle = Stroke(width = 5f, join = StrokeJoin.Round)
                            ),
                            modifier = Modifier.padding(bottom = 22.dp)
                        )
                        BeoutPosterCard(e, onOpen, Modifier.offset(x = (-14).dp))
                    }
                } else {
                    BeoutPosterCard(e, onOpen)
                }
            }
        }
    }
}

/**
 * beOUT Cinema poster: a clean picture. On focus it grows, gets a white frame and a violet glow,
 * shows its name under it and paints the screen backdrop with the title's picture.
 */
@Composable
fun BeoutPosterCard(e: BeoutEntry, onOpen: (BeoutEntry) -> Unit, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    val backdrop = LocalAmbientBackdrop.current
    Column(modifier.width(140.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TvClickableSurface(
            onClick = { onOpen(e) },
            modifier = Modifier
                .size(width = 140.dp, height = 210.dp)
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) backdrop?.show(e.backdrop ?: e.poster, "card")
                },
            shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Card),
            colors = ClickableSurfaceDefaults.colors(containerColor = AppColors.SurfaceElevated, focusedContainerColor = AppColors.SurfaceElevated),
            border = ClickableSurfaceDefaults.border(
                focusedBorder = Border(BorderStroke(3.dp, com.streamvault.app.ui.design.BeoutColors.FocusRing), shape = com.streamvault.app.ui.design.BeoutShapes.Card)
            ),
            glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow(elevationColor = com.streamvault.app.ui.design.BeoutColors.BrandFuchsia.copy(alpha = 0.45f), elevation = 18.dp)),
            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.07f)
        ) {
            Box(Modifier.fillMaxSize()) {
                AsyncImage(
                    model = e.poster,
                    contentDescription = e.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (e.poster == null) {
                    Text(
                        text = e.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = AppColors.TextPrimary,
                        maxLines = 4,
                        modifier = Modifier.align(Alignment.Center).padding(10.dp)
                    )
                }
                // beOUT 2: no light sweep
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
        // beOUT 2: the name and rating stay visible under every poster
        Column {
            Text(
                text = e.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (focused) Color.White else AppColors.TextPrimary.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (e.rating > 0) {
                Text(
                    text = "\u2605 " + ratingText(e.rating),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = com.streamvault.app.ui.design.BeoutColors.Gold
                )
            }
        }
    }
}

/** The platforms rail: one tile per platform the subscription has groups of. */
@Composable
fun BeoutPlatformsRail(tiles: List<BeoutPlatformTile>, onOpen: (BeoutPlatformTile) -> Unit) {
    if (tiles.isEmpty()) return
    Column(Modifier.fillMaxWidth()) {
        BeoutRailTitle(stringResource(R.string.beout_row_platforms))
        LazyRow(contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(tiles, key = { it.platform.id }) { tile ->
                TvClickableSurface(
                    onClick = { onOpen(tile) },
                    modifier = Modifier.size(width = 196.dp, height = 98.dp),
                    shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Card),
                    colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xF2F5F2FB), focusedContainerColor = Color.White),
                    border = ClickableSurfaceDefaults.border(
                        focusedBorder = Border(BorderStroke(3.dp, com.streamvault.app.ui.design.BeoutColors.FocusRing), shape = com.streamvault.app.ui.design.BeoutShapes.Card)
                    ),
                    glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow(elevationColor = AppColors.Brand.copy(alpha = 0.6f), elevation = 16.dp)),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.08f)
                ) {
                    Box(Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 24.dp), contentAlignment = Alignment.Center) {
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
