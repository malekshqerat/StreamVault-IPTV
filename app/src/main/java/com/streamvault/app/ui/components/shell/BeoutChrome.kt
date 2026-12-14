package com.streamvault.app.ui.components.shell

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloat
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.navigation.Routes
import com.streamvault.core.ui.design.AppColors
import com.streamvault.core.ui.interaction.TvClickableSurface
import com.streamvault.core.ui.interaction.rememberTvInteractionSounds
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

    /** True once the page scrolled past its hero: the picture then dims so the rows stay clear. */
    var scrolled by mutableStateOf(false)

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


/**
 * beOUT Cinema screensaver: after some minutes without a key press (5 unless the panel says otherwise), the pictures of the titles you looked at
 * drift slowly across the screen with the beOUT emblem and the clock (like Apple TV). Any key closes it.
 * Not used on Live TV, where the preview may be playing.
 */
@Composable
fun BeoutScreensaver(backdrop: AmbientBackdrop, idle: BeoutIdleState) {
    LaunchedEffect(idle.lastInput) {
        idle.active = false
        // the delay and the switch come from the beOUT panel
        if (!com.streamvault.app.beout.BeoutConfig.screensaver) return@LaunchedEffect
        delay(com.streamvault.app.beout.BeoutConfig.screensaverMinutes * 60_000L)
        idle.active = true
    }
    if (!idle.active) return
    BeoutScreensaverContent(backdrop)
}

/**
 * beOUT 1.10.1 screensaver: wide pictures of the subscription moving slowly, with the title and rating, the time
 * and date, the last title watched and tonight's match. Everything shifts a little every minute (OLED care).
 */
@Composable
private fun BeoutScreensaverContent(backdrop: AmbientBackdrop) {
    val vm: com.streamvault.app.ui.screens.beout.BeoutScreensaverViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val saver by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.load() }
    val slides = saver.slides.ifEmpty {
        backdrop.recent.toList().map { com.streamvault.app.ui.screens.beout.SaverSlide(title = "", meta = "", rating = 0f, image = it, wide = true) }
    }
    var index by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    var shift by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        var ticks = 0
        while (true) {
            delay(1_000)
            now = System.currentTimeMillis()
            ticks++
            if (ticks % 12 == 0) index += 1
            if (ticks % 60 == 0) shift = (shift + 1) % 4
        }
    }
    val locale = java.util.Locale.getDefault()
    val clock = java.text.SimpleDateFormat("HH:mm", locale).format(java.util.Date(now))
    val date = java.text.SimpleDateFormat("EEEE d MMMM", locale).format(java.util.Date(now))
    val dx = listOf(0, 10, 0, -10)[shift].dp
    val dy = listOf(0, -8, 8, 0)[shift].dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(10f)
            .background(AppColors.Canvas)
    ) {
        if (slides.isEmpty()) {
            // no pictures yet: a slow beOUT gradient instead of a black screen
            val flow = androidx.compose.animation.core.rememberInfiniteTransition(label = "saverFlow")
            val t by flow.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(tween(14_000), androidx.compose.animation.core.RepeatMode.Reverse),
                label = "saverFlowT"
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(com.streamvault.app.ui.design.BeoutColors.BrandViolet.copy(alpha = 0.55f), AppColors.Canvas),
                            center = androidx.compose.ui.geometry.Offset(400f + 900f * t, 300f + 200f * t),
                            radius = 1100f
                        )
                    )
            )
        } else {
            val slide = slides[index % slides.size]
            Crossfade(targetState = slide, animationSpec = tween(1_600), label = "saverPicture") { current ->
                val zoom = remember(current) { androidx.compose.animation.core.Animatable(1f) }
                LaunchedEffect(current) { zoom.animateTo(1.1f, tween(13_000)) }
                Box(Modifier.fillMaxSize()) {
                    if (!current.wide) {
                        // a tall poster: blurred-looking fill behind, the poster itself on the side
                        AsyncImage(
                            model = current.image,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.35f,
                            modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = 1.3f; scaleY = 1.3f }
                        )
                    }
                    AsyncImage(
                        model = current.image,
                        contentDescription = null,
                        contentScale = if (current.wide) ContentScale.Crop else ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = zoom.value
                                scaleY = zoom.value
                            }
                    )
                }
            }
        }
        // fades that keep the text readable
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0f to AppColors.Canvas.copy(alpha = 0.55f), 0.3f to Color.Transparent, 0.55f to Color.Transparent, 1f to AppColors.Canvas.copy(alpha = 0.95f)))
        )

        // time and date
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 40.dp, end = 56.dp)
                .offset(x = dx, y = dy),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = clock,
                fontSize = androidx.compose.ui.unit.TextUnit(64f, androidx.compose.ui.unit.TextUnitType.Sp),
                fontWeight = androidx.compose.ui.text.font.FontWeight.Light,
                color = Color.White
            )
            Text(text = date, color = AppColors.TextSecondary, style = MaterialTheme.typography.titleMedium)
        }
        Image(
            painter = painterResource(R.drawable.beout_mark),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 44.dp, start = 56.dp)
                .offset(x = dx, y = dy)
                .size(width = 40.dp, height = 42.dp)
        )

        // the picture's title
        val current = slides.getOrNull(index % slides.size.coerceAtLeast(1))
        if (current != null && current.title.isNotBlank()) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 56.dp, bottom = 48.dp)
                    .offset(x = dx, y = dy)
                    .fillMaxWidth(0.5f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(stringResource(R.string.beout_saver_featured), color = com.streamvault.app.ui.design.BeoutColors.BrandFuchsia, style = MaterialTheme.typography.labelLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text(current.title, color = Color.White, style = MaterialTheme.typography.displaySmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (current.meta.isNotBlank()) Text(current.meta, color = AppColors.TextSecondary, style = MaterialTheme.typography.titleSmall)
                    if (current.rating > 0f) Text("\u2605 " + String.format(java.util.Locale.US, "%.1f", current.rating), color = com.streamvault.app.ui.design.BeoutColors.Gold, style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }

        // the last title watched and tonight's match
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 56.dp, bottom = 48.dp)
                .offset(x = dx, y = dy)
                .width(360.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            saver.continueWatching?.let { c -> SaverContinueCard(c) }
            saver.match?.let { m -> SaverMatchCard(m) }
        }
    }
}

@Composable
private fun SaverContinueCard(c: com.streamvault.app.ui.screens.beout.SaverContinue) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.CanvasElevated.copy(alpha = 0.86f), com.streamvault.app.ui.design.BeoutShapes.Card)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = c.image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 46.dp, height = 68.dp)
                .background(AppColors.SurfaceElevated, com.streamvault.app.ui.design.BeoutShapes.Small)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(R.string.beout_saver_continue), color = com.streamvault.app.ui.design.BeoutColors.BrandFuchsia, style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(c.title, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (c.subtitle.isNotBlank()) Text(c.subtitle, color = AppColors.TextTertiary, style = MaterialTheme.typography.labelSmall)
            Box(Modifier.fillMaxWidth().height(4.dp).background(Color.White.copy(alpha = 0.14f), com.streamvault.app.ui.design.BeoutShapes.Small)) {
                Box(Modifier.fillMaxWidth(c.progress).height(4.dp).background(com.streamvault.app.ui.design.BeoutColors.BrandFuchsia, com.streamvault.app.ui.design.BeoutShapes.Small))
            }
        }
    }
}

@Composable
private fun SaverMatchCard(m: com.streamvault.app.ui.screens.beout.BeoutMatch) {
    val time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(m.startMs))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.CanvasElevated.copy(alpha = 0.86f), com.streamvault.app.ui.design.BeoutShapes.Card)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (m.live) {
                Text(
                    "\u25CF " + stringResource(R.string.card_live_badge),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    modifier = Modifier.background(AppColors.Live, com.streamvault.app.ui.design.BeoutShapes.Small).padding(horizontal = 6.dp, vertical = 1.dp)
                )
            } else {
                Text(stringResource(R.string.beout_saver_today) + " \u00B7 " + time, color = com.streamvault.app.ui.design.BeoutColors.BrandFuchsia, style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
            Text(m.competitionName, color = AppColors.TextTertiary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = m.homeCrest, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(26.dp))
            Text(m.home, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(
                if (m.homeScore != null && m.awayScore != null) "${m.homeScore} - ${m.awayScore}" else "\u00D7",
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Text(m.away, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
            AsyncImage(model = m.awayCrest, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(26.dp))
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
        // below the hero the picture fades back, so it never mixes with the cards
        val dim by androidx.compose.animation.core.animateFloatAsState(if (state.scrolled) 1f else 0f, tween(300), label = "backdropDim")
        if (dim > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(AppColors.Canvas.copy(alpha = dim))
            )
        }
    }
}

/** Tells the screen's backdrop when this list has scrolled past its first item (the hero). */
@Composable
fun TrackBackdropScroll(listState: androidx.compose.foundation.lazy.LazyListState) {
    val backdrop = LocalAmbientBackdrop.current ?: return
    LaunchedEffect(listState, backdrop) {
        androidx.compose.runtime.snapshotFlow { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 160 }
            .collect { backdrop.scrolled = it }
    }
    // leaving the page brings the picture back for the next one
    androidx.compose.runtime.DisposableEffect(backdrop) {
        onDispose { backdrop.scrolled = false }
    }
}

/**
 * beOUT Signature side menu. Closed it is a thin column of icons (the current section has the logo ribbon mark),
 * so the screen keeps its space; when you move onto it, it opens over the content with the section names
 * in Reem Kufi, and closes again when you leave it. Right side in Arabic, left in English.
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
    // opens when the remote/keyboard focus is inside it, or when the mouse is over it (Android players on a PC)
    var focusedInside by remember { mutableStateOf(false) }
    val hoverSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val hovered by hoverSource.collectIsHoveredAsState()
    val expanded = focusedInside || hovered
    val width by animateDpAsState(if (expanded) 236.dp else BeoutRailWidth, tween(180), label = "railWidth")
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val fade = if (expanded) {
        listOf(AppColors.CanvasElevated, AppColors.CanvasElevated.copy(alpha = 0.97f), Color.Transparent)
    } else {
        listOf(AppColors.Canvas.copy(alpha = 0.9f), AppColors.Canvas.copy(alpha = 0.5f), Color.Transparent)
    }
    val active = items.filter { currentRoute.startsWith(it.route) }.maxByOrNull { it.route.length }
    val words = items.filter { it.id != "search" && it.id != "settings" }
    val tools = items.filter { it.id == "search" || it.id == "settings" }

    Box(
        modifier = modifier
            .zIndex(2f)
            .fillMaxHeight()
            .width(if (expanded) width + 40.dp else width)
            .hoverable(hoverSource)
            .background(Brush.horizontalGradient(if (rtl) fade.reversed() else fade))
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(width)
                .onFocusChanged { focusedInside = it.hasFocus }
                .focusProperties {
                    onEnter = { active?.let { requesters[it.route] }?.requestFocus() }
                }
                .focusGroup()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 6.dp, bottom = 16.dp)) {
                Image(
                    painter = painterResource(R.drawable.beout_mark),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(width = 34.dp, height = 36.dp)
                )
                if (expanded) {
                    BeoutWordmark(size = 20.sp, modifier = Modifier.padding(start = 12.dp))
                }
            }
            words.forEach { item ->
                RailWord(
                    item = item,
                    selected = item == active,
                    expanded = expanded,
                    requester = requesters.getValue(item.route),
                    onClick = { if (item != active) onNavigate(item.route) }
                )
            }
            Spacer(Modifier.weight(1f))
            tools.forEach { item ->
                RailWord(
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

/** The slanted violet-to-fuchsia bar of the logo, shown beside the current or focused section. */
@Composable
fun RibbonMark(height: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier.size(width = 9.dp, height = height)) {
        val skew = size.width * 0.55f
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(skew, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - skew, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(path, Brush.verticalGradient(listOf(com.streamvault.app.ui.design.BeoutColors.BrandViolet, com.streamvault.app.ui.design.BeoutColors.BrandFuchsia)))
    }
}

@Composable
private fun RailWord(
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
            .height(46.dp)
            .then(if (expanded) Modifier.fillMaxWidth() else Modifier.width(52.dp)),
        shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Small),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected && !expanded) AppColors.BrandMuted else Color.Transparent,
            focusedContainerColor = if (expanded) com.streamvault.app.ui.design.BeoutColors.Glass else AppColors.Focus
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f)
    ) {
        if (expanded) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selected || focused) RibbonMark(height = if (selected) 24.dp else 18.dp) else Spacer(Modifier.width(9.dp))
                Text(
                    text = label,
                    fontFamily = com.streamvault.app.ui.design.KufiFamily,
                    fontSize = if (selected) 22.sp else 18.sp,
                    fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = if (selected || focused) AppColors.TextPrimary else AppColors.TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = label,
                    tint = when {
                        focused -> AppColors.Canvas
                        selected -> AppColors.BrandStrong
                        else -> AppColors.TextSecondary
                    },
                    modifier = Modifier.size(24.dp)
                )
                if (selected) {
                    RibbonMark(
                        height = 16.dp,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 1.dp)
                    )
                }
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
    private fun solid(name: String, vararg paths: String): ImageVector {
        val b = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        paths.forEach { d -> b.addPath(pathData = addPathNodes(d), fill = SolidColor(Color.Black)) }
        return b.build()
    }

    // player
    val Play = solid("play", "M8 5.2v13.6a1 1 0 0 0 1.5.86l11-6.8a1 1 0 0 0 0-1.72l-11-6.8A1 1 0 0 0 8 5.2z")
    val Pause = solid("pause", "M7 4h3a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z", "M14 4h3a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1h-3a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z")
    val Back10 = line("back10", "M4 12a8 8 0 1 0 2.4-5.7", "M4 3v4h4", "M10 10v5", "M13 10h2v5h-2z")
    val Forward10 = line("forward10", "M20 12a8 8 0 1 1-2.4-5.7", "M20 3v4h-4", "M9 10v5", "M12 10h2v5h-2z")
    val Subtitles = line("subtitles", "M4 5h16a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1z", "M7 14h4M13 14h4M7 10h2M11 10h6")
    val Audio = line("audio", "M4 10v4M8 7v10M12 4v16M16 8v8M20 11v2")
    val Quality = line("quality", "M4 5h16a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1z", "M7 9v6M7 12h3M10 9v6M14 9v6h2a2 2 0 0 0 2-2v-2a2 2 0 0 0-2-2z")
    val Episodes = line("episodes", "M4 6h11M4 12h11M4 18h11", "M19 6v.01M19 12v.01M19 18v.01")
    val Speed = line("speed", "M4 16a8 8 0 1 1 16 0", "M12 16l4-5", "M4 20h16")
    val More = line("more", "M5 12v.01M12 12v.01M19 12v.01")
    val Volume = line("volume", "M4 9h3l5-4v14l-5-4H4z", "M16 9a4 4 0 0 1 0 6", "M18.5 6.5a8 8 0 0 1 0 11")
    val Muted = line("muted", "M4 9h3l5-4v14l-5-4H4z", "M16 9l5 6M21 9l-5 6")
    val Pip = line("pip", "M4 5h16a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1z", "M12 12h6v4h-6z")
    val Cast = line("cast", "M3 8V6a1 1 0 0 1 1-1h16a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1h-6", "M3 12a7 7 0 0 1 7 7M3 16a3 3 0 0 1 3 3M3 19v.01")
    val Aspect = line("aspect", "M4 5h16a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1z", "M7 11V8h3M17 13v3h-3")
    val Timer = line("timer", "M12 21a8 8 0 1 0 0-16a8 8 0 1 0 0 16z", "M12 9v4l2 2", "M10 2h4")
    val Moon = line("moon", "M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z")
    val Sync = line("sync", "M4 9a8 8 0 0 1 14-3l2 2", "M20 4v4h-4", "M20 15a8 8 0 0 1-14 3l-2-2", "M4 20v-4h4")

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
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("beout_config", android.content.Context.MODE_PRIVATE) }
    // the TV app message first, then the panel's Notices meant for the player; each is shown once
    var seenIds by remember { mutableStateOf(prefs.getStringSet("notices_seen", emptySet()).orEmpty() + listOfNotNull(prefs.getString("notice_seen", null))) }
    val notice = (listOfNotNull(com.streamvault.app.beout.BeoutConfig.notice) + com.streamvault.app.beout.BeoutConfig.panelNotices)
        .firstOrNull { it.id !in seenIds } ?: return
    var seen by remember(notice.id) { mutableStateOf(false) }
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
                .background(AppColors.SurfaceElevated, com.streamvault.app.ui.design.BeoutShapes.Card)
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
                    val next = seenIds + notice.id
                    prefs.edit().putStringSet("notices_seen", next.toList().takeLast(50).toSet()).apply()
                    seenIds = next
                    seen = true
                },
                modifier = Modifier.focusRequester(okRequester),
                shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Button),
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

/**
 * Forced update from the beOUT panel (update.minVersionCode): an older app shows only this screen,
 * with a button that downloads the newest version.
 */
@Composable
fun BeoutForceUpdateHost() {
    val min = com.streamvault.app.beout.BeoutConfig.minVersionCode
    if (min <= 0 || com.streamvault.app.BuildConfig.VERSION_CODE >= min) return
    val context = androidx.compose.ui.platform.LocalContext.current
    val buttonRequester = remember { FocusRequester() }
    LaunchedEffect(min) { runCatching { buttonRequester.requestFocus() } }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(20f)
            .background(AppColors.Canvas)
            .onPreviewKeyEvent { it.key != androidx.compose.ui.input.key.Key.DirectionCenter && it.key != androidx.compose.ui.input.key.Key.Enter },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Image(painter = painterResource(R.drawable.beout_mark), contentDescription = null, modifier = Modifier.size(width = 64.dp, height = 68.dp))
            Text(stringResource(R.string.beout_update_required_title), style = MaterialTheme.typography.headlineMedium, color = AppColors.TextPrimary)
            Text(
                stringResource(R.string.beout_update_required_text),
                style = MaterialTheme.typography.bodyLarge,
                color = AppColors.TextSecondary,
                modifier = Modifier.width(520.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            TvClickableSurface(
                onClick = {
                    runCatching {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://github.com/malekshqerat/StreamVault-IPTV/releases/latest/download/beOUT-Streams.apk")
                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                },
                modifier = Modifier.focusRequester(buttonRequester),
                shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Button),
                colors = ClickableSurfaceDefaults.colors(containerColor = AppColors.Focus, focusedContainerColor = AppColors.Focus),
                border = ClickableSurfaceDefaults.border(
                    focusedBorder = androidx.tv.material3.Border(androidx.compose.foundation.BorderStroke(3.dp, com.streamvault.app.ui.design.BeoutColors.FocusRing), shape = com.streamvault.app.ui.design.BeoutShapes.Button)
                )
            ) {
                Text(
                    stringResource(R.string.beout_update_required_button),
                    style = MaterialTheme.typography.titleSmall,
                    color = AppColors.Canvas,
                    modifier = Modifier.padding(horizontal = 30.dp, vertical = 12.dp)
                )
            }
        }
    }
}

/** beOUT: a small Search button in the top corner of Home, Movies, Series and Live TV. */
@Composable
fun BeoutSearchButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    val label = stringResource(R.string.search_title)
    TvClickableSurface(
        onClick = onClick,
        modifier = modifier
            .zIndex(3f)
            .onFocusChanged { focused = it.isFocused },
        shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Small),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = AppColors.Canvas.copy(alpha = 0.6f),
            focusedContainerColor = AppColors.Focus
        ),
        border = ClickableSurfaceDefaults.border(
            border = androidx.tv.material3.Border(androidx.compose.foundation.BorderStroke(1.dp, com.streamvault.app.ui.design.BeoutColors.GlassLine), shape = com.streamvault.app.ui.design.BeoutShapes.Small),
            focusedBorder = androidx.tv.material3.Border(androidx.compose.foundation.BorderStroke(2.dp, com.streamvault.app.ui.design.BeoutColors.FocusRing), shape = com.streamvault.app.ui.design.BeoutShapes.Small)
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(BeoutIcons.Search, contentDescription = null, tint = if (focused) AppColors.Canvas else AppColors.TextPrimary, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = if (focused) AppColors.Canvas else AppColors.TextPrimary, maxLines = 1)
        }
    }
}


/**
 * beOUT 1.10.1 wordmark, set in type instead of a picture: a light lilac "be" and a bold white "OUT",
 * evenly spaced; [streams] adds the small spaced "STREAMS" line under it.
 */
@Composable
fun BeoutWordmark(
    size: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
    streams: Boolean = false,
    letterSpacing: androidx.compose.ui.unit.TextUnit = (size.value * 0.06f).sp
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = androidx.compose.ui.text.buildAnnotatedString {
                withStyle(androidx.compose.ui.text.SpanStyle(color = com.streamvault.app.ui.design.BeoutColors.BrandFuchsia, fontWeight = androidx.compose.ui.text.font.FontWeight.Normal)) { append("be") }
                withStyle(androidx.compose.ui.text.SpanStyle(color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) { append("OUT") }
            },
            fontFamily = com.streamvault.core.ui.design.InterFamily,
            fontSize = size,
            letterSpacing = letterSpacing,
            maxLines = 1
        )
        if (streams) {
            Text(
                text = "STREAMS",
                fontFamily = com.streamvault.core.ui.design.InterFamily,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                fontSize = (size.value * 0.3f).sp,
                letterSpacing = (size.value * 0.22f).sp,
                color = AppColors.TextSecondary,
                maxLines = 1
            )
        }
    }
}
