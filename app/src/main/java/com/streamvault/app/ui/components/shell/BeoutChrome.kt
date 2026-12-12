package com.streamvault.app.ui.components.shell

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloat
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.navigation.Routes
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.interaction.TvClickableSurface
import com.streamvault.app.ui.interaction.rememberTvInteractionSounds
import kotlinx.coroutines.delay

/** Width of the collapsed side rail; screen content starts after it. */
val BeoutRailWidth = 84.dp

/**
 * beOUT Cinema: the picture behind a whole screen. The hero and the cards set it when they get the focus,
 * so the screen takes the colours of the title you stand on (like Apple TV and Netflix on a TV).
 */
@Stable
class AmbientBackdrop {
    var url by mutableStateOf<String?>(null)
        private set
    /** Who set the picture last ("hero" or "card"); the hero slide show only replaces its own picture. */
    var owner by mutableStateOf<String?>(null)
        private set

    /** The last pictures shown, for the screensaver. */
    val recent = androidx.compose.runtime.mutableStateListOf<String>()

    fun show(url: String?, owner: String) {
        if (url.isNullOrBlank()) return
        this.url = url
        this.owner = owner
        if (recent.lastOrNull() != url) {
            recent.remove(url)
            recent.add(url)
            if (recent.size > 15) recent.removeAt(0)
        }
    }
}

/** When the user last pressed a key, and whether the screensaver is on. */
@Stable
class BeoutIdleState {
    var lastInput by androidx.compose.runtime.mutableLongStateOf(System.currentTimeMillis())
        private set
    var active by mutableStateOf(false)

    fun touch() {
        lastInput = System.currentTimeMillis()
    }
}

private const val SCREENSAVER_DELAY_MS = 5 * 60_000L

/**
 * beOUT Cinema screensaver: after 5 minutes without a key press, the pictures of the titles you looked at
 * drift slowly across the screen with the beOUT emblem and the clock (like Apple TV). Any key closes it.
 * Not used on Live TV, where the preview may be playing.
 */
@Composable
fun BeoutScreensaver(backdrop: AmbientBackdrop, idle: BeoutIdleState) {
    LaunchedEffect(idle.lastInput) {
        idle.active = false
        delay(SCREENSAVER_DELAY_MS)
        idle.active = true
    }
    if (!idle.active) return
    val pictures = backdrop.recent.toList()
    var index by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var clock by remember { mutableStateOf(java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(9_000)
            index += 1
            clock = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        }
    }
    val drift = androidx.compose.animation.core.rememberInfiniteTransition(label = "saverDrift")
    val scale by drift.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = tween(9_000),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "saverScale"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(10f)
            .background(AppColors.Canvas)
    ) {
        if (pictures.isNotEmpty()) {
            Crossfade(targetState = pictures[index % pictures.size], animationSpec = tween(1_500), label = "saverPicture") { url ->
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                )
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0f to Color.Transparent, 0.6f to Color.Transparent, 1f to AppColors.Canvas.copy(alpha = 0.9f)))
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 56.dp, bottom = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.beout_mark),
                contentDescription = null,
                modifier = Modifier.size(width = 52.dp, height = 54.dp)
            )
            Text(
                text = clock,
                fontSize = androidx.compose.ui.unit.TextUnit(56f, androidx.compose.ui.unit.TextUnitType.Sp),
                fontWeight = androidx.compose.ui.text.font.FontWeight.Light,
                color = AppColors.TextPrimary
            )
        }
    }
}

val LocalAmbientBackdrop = staticCompositionLocalOf<AmbientBackdrop?> { null }

/** The full-screen picture with the dark fades that keep text readable. Changes with a soft cross-fade. */
@Composable
fun AmbientBackdropLayer(state: AmbientBackdrop, modifier: Modifier = Modifier) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // wait a moment before loading, so moving fast along a row does not load every picture
    var shown by remember { mutableStateOf(state.url) }
    LaunchedEffect(state.url) {
        if (shown != null) delay(280)
        shown = state.url
    }
    Box(modifier.fillMaxSize()) {
        Crossfade(targetState = shown, animationSpec = tween(450), label = "ambientBackdrop") { url ->
            if (url != null) {
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        val side = listOf(AppColors.Canvas, AppColors.Canvas.copy(alpha = 0.9f), AppColors.Canvas.copy(alpha = 0.25f), Color.Transparent)
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(if (rtl) side.reversed() else side))
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0f to Color.Transparent, 0.45f to Color.Transparent, 0.78f to AppColors.Canvas.copy(alpha = 0.92f), 1f to AppColors.Canvas))
        )
    }
}

/**
 * beOUT Cinema: the side rail. Icons only on the screen edge (right in Arabic, left in English);
 * it opens with the names when it gets the focus, over the content, so nothing on the screen moves.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BeoutSideRail(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = remember(com.streamvault.app.beout.BeoutConfig.nav) { beoutRailItems() }
    val requesters = remember(items) { items.associate { it.route to FocusRequester() } }
    var expanded by remember { mutableStateOf(false) }
    val width by animateDpAsState(if (expanded) 236.dp else BeoutRailWidth, tween(180), label = "railWidth")
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val fade = if (expanded) {
        listOf(AppColors.CanvasElevated, AppColors.CanvasElevated.copy(alpha = 0.96f), Color.Transparent)
    } else {
        listOf(AppColors.Canvas.copy(alpha = 0.92f), AppColors.Canvas.copy(alpha = 0.55f), Color.Transparent)
    }
    val active = items.filter { currentRoute.startsWith(it.route) }.maxByOrNull { it.route.length }

    Box(
        modifier = modifier
            .zIndex(2f)
            .fillMaxHeight()
            .width(if (expanded) width + 40.dp else width)
            .background(Brush.horizontalGradient(if (rtl) fade.reversed() else fade))
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(width)
                .onFocusChanged { expanded = it.hasFocus }
                .focusProperties {
                    onEnter = { active?.let { requesters[it.route] }?.requestFocus() }
                }
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)) {
                Image(
                    painter = painterResource(R.drawable.beout_mark),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(width = 36.dp, height = 38.dp)
                )
                if (expanded) {
                    Image(
                        painter = painterResource(R.drawable.beout_wordmark),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.padding(start = 12.dp).height(22.dp)
                    )
                }
            }
            items.forEach { item ->
                if (item.route == Routes.SETTINGS) Spacer(Modifier.weight(1f))
                RailItem(
                    item = item,
                    selected = item == active,
                    expanded = expanded,
                    requester = requesters.getValue(item.route),
                    onClick = { if (item != active) onNavigate(item.route) }
                )
            }
        }
    }
}

@Composable
private fun RailItem(
    item: RailDestination,
    selected: Boolean,
    expanded: Boolean,
    requester: FocusRequester,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val sounds = rememberTvInteractionSounds()
    val label = stringResource(item.labelRes)
    TvClickableSurface(
        onClick = {
            sounds.playSelect()
            onClick()
        },
        modifier = Modifier
            .focusRequester(requester)
            .onFocusChanged {
                if (it.isFocused && !focused) sounds.playNavigate()
                focused = it.isFocused
            }
            .height(44.dp)
            .then(if (expanded) Modifier.fillMaxWidth() else Modifier.width(48.dp)),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) AppColors.BrandMuted else Color.Transparent,
            focusedContainerColor = AppColors.Focus
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f)
    ) {
        val tint = when {
            focused -> AppColors.Canvas
            selected -> AppColors.BrandStrong
            else -> AppColors.TextSecondary
        }
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(imageVector = item.icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
            if (expanded) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (focused) AppColors.Canvas else if (selected) AppColors.TextPrimary else AppColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class RailDestination(val id: String, val route: String, @StringRes val labelRes: Int, val icon: ImageVector)

private val ALL_RAIL_ITEMS = listOf(
    RailDestination("search", Routes.SEARCH, R.string.search_title, BeoutIcons.Search),
    RailDestination("home", Routes.HOME, R.string.nav_home, BeoutIcons.Home),
    RailDestination("live", Routes.LIVE_TV, R.string.nav_live_tv, BeoutIcons.Live),
    RailDestination("movies", Routes.MOVIES, R.string.nav_movies, BeoutIcons.Movies),
    RailDestination("series", Routes.SERIES, R.string.nav_series, BeoutIcons.Series),
    RailDestination("sports", com.streamvault.app.ui.screens.beout.BeoutRoutes.SPORTS, R.string.beout_nav_sports, BeoutIcons.Sports),
    RailDestination("mylist", com.streamvault.app.ui.screens.beout.BeoutRoutes.MY_LIST, R.string.beout_row_my_list, BeoutIcons.Heart),
    RailDestination("guide", Routes.EPG, R.string.nav_epg, BeoutIcons.Guide),
    RailDestination("settings", Routes.SETTINGS, R.string.nav_settings, BeoutIcons.Settings)
)

/** The buttons shown and their order come from the beOUT panel (see BeoutConfig.nav). */
private fun beoutRailItems(): List<RailDestination> {
    val order = com.streamvault.app.beout.BeoutConfig.nav
    val byId = ALL_RAIL_ITEMS.associateBy { it.id }
    val list = order.mapNotNull { byId[it] }
    return if (list.any { it.id == "settings" }) list else list + byId.getValue("settings")
}

/** Line icons of beOUT Cinema (24 x 24, 2 px stroke), drawn from SVG path data. */
object BeoutIcons {
    private fun line(name: String, vararg paths: String): ImageVector {
        val b = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        paths.forEach { d ->
            b.addPath(
                pathData = addPathNodes(d),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
        return b.build()
    }

    val Home = line("home", "M3 11l9-7 9 7v9a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z")
    val Search = line("search", "M4 11a7 7 0 1 0 14 0a7 7 0 1 0 -14 0", "M20 20l-3.5-3.5")
    val Live = line("live", "M5 6h14a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z", "M8 2l4 4 4-4")
    val Movies = line("movies", "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z", "M7 3v18M17 3v18M3 8h4M3 16h4M17 8h4M17 16h4")
    val Series = line("series", "M5 7h14a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2z", "M6 4h12")
    val Heart = line("heart", "M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10z")
    val Guide = line("guide", "M4 5h16M4 12h16M4 19h16", "M9 5v14")
    val Plus = line("plus", "M12 5v14M5 12h14")
    val Sports = line("sports", "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0", "M12 7l4 3-1.5 5h-5L8 10z", "M12 3v4M16 10l4.5-1.5M14.5 15l2.5 4M9.5 15L7 19M8 10L3.5 8.5")
    val Settings = line(
        "settings",
        "M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0",
        "M19 12a7 7 0 0 0-.1-1.2l2-1.6-2-3.4-2.4 1a7 7 0 0 0-2-1.2L14 3h-4l-.5 2.6a7 7 0 0 0-2 1.2l-2.4-1-2 3.4 2 1.6A7 7 0 0 0 5 12c0 .4 0 .8.1 1.2l-2 1.6 2 3.4 2.4-1a7 7 0 0 0 2 1.2L10 21h4l.5-2.6a7 7 0 0 0 2-1.2l2.4 1 2-3.4-2-1.6c.1-.4.1-.8.1-1.2z"
    )
}

/**
 * A message from the beOUT panel (BeoutConfig.notice), shown once per message id over any screen with the side rail.
 */
@Composable
fun BeoutNoticeHost() {
    val notice = com.streamvault.app.beout.BeoutConfig.notice ?: return
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("beout_config", android.content.Context.MODE_PRIVATE) }
    var seen by remember(notice.id) { mutableStateOf(prefs.getString("notice_seen", null) == notice.id) }
    if (seen) return
    val okRequester = remember { FocusRequester() }
    LaunchedEffect(notice.id) { runCatching { okRequester.requestFocus() } }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(5f)
            .background(AppColors.Canvas.copy(alpha = 0.82f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(560.dp)
                .background(AppColors.SurfaceElevated, RoundedCornerShape(24.dp))
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.beout_mark),
                contentDescription = null,
                modifier = Modifier.size(width = 40.dp, height = 42.dp)
            )
            if (notice.title.isNotBlank()) {
                Text(notice.title, style = MaterialTheme.typography.headlineSmall, color = AppColors.TextPrimary)
            }
            Text(notice.text, style = MaterialTheme.typography.bodyLarge, color = AppColors.TextSecondary)
            TvClickableSurface(
                onClick = {
                    prefs.edit().putString("notice_seen", notice.id).apply()
                    seen = true
                },
                modifier = Modifier.focusRequester(okRequester),
                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(99.dp)),
                colors = ClickableSurfaceDefaults.colors(containerColor = AppColors.Brand, focusedContainerColor = AppColors.Focus)
            ) {
                Text(
                    text = stringResource(R.string.beout_notice_ok),
                    style = MaterialTheme.typography.titleSmall,
                    color = AppColors.Canvas,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 11.dp)
                )
            }
        }
    }
}
