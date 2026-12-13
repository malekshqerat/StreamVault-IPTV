package com.streamvault.app.ui.screens.player.overlay

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.streamvault.app.R
import com.streamvault.app.ui.interaction.TvClickableSurface
import com.streamvault.app.ui.components.shell.RibbonMark
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.design.BeoutShapes
import com.streamvault.app.ui.screens.settings.subtitleBackgroundColorOptions
import com.streamvault.app.ui.screens.settings.subtitleSizeOptions
import com.streamvault.app.ui.screens.settings.subtitleTextColorOptions

/** Opens the beOUT panel from inside the controls ("More"). Null outside the player. */
val LocalOpenBeoutPanel = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit)?> { null }

/** The current season's episodes for the strip above the player controls. */
data class DeckEpisodes(
    val episodes: List<com.streamvault.domain.model.Episode>,
    val currentEpisodeId: Long,
    val onPlay: (com.streamvault.domain.model.Episode) -> Unit
)

val LocalDeckEpisodes = androidx.compose.runtime.staticCompositionLocalOf<DeckEpisodes?> { null }

/** One row of the beOUT panel: a name, its current value and what it opens or does. */
data class BeoutPanelAction(
    val label: String,
    val value: String? = null,
    val onClick: () -> Unit
)

/** One tab of the beOUT panel. [subtitleStyle] adds the size / colour / background pickers under the rows. */
data class BeoutPanelTab(
    val label: String,
    val icon: ImageVector,
    val actions: List<BeoutPanelAction>,
    val subtitleStyle: Boolean = false
)

/**
 * beOUT 1.8.1 panel: opened with a long press on OK (or "More"). It sits on the screen edge with the tabs in a
 * column and the choices beside them; the video keeps playing. Back closes it.
 */
@Composable
fun PlayerBeoutPanel(
    tabs: List<BeoutPanelTab>,
    initialTab: Int,
    subtitleScale: Float,
    subtitleColor: Int,
    subtitleBackground: Int,
    onSubtitleScale: (Float) -> Unit,
    onSubtitleColor: (Int) -> Unit,
    onSubtitleBackground: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (tabs.isEmpty()) return
    var selected by remember { mutableIntStateOf(initialTab.coerceIn(0, tabs.lastIndex)) }
    val tabRequesters = remember(tabs.size) { List(tabs.size) { FocusRequester() } }
    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        runCatching { tabRequesters[selected].requestFocus() }
    }
    val context = LocalContext.current
    val tab = tabs[selected.coerceIn(0, tabs.lastIndex)]

    Row(
        modifier = modifier
            .fillMaxHeight()
            .width(500.dp)
            .background(AppColors.CanvasElevated)
            .focusGroup()
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(100.dp)
                .background(AppColors.Canvas)
                .padding(vertical = 26.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            tabs.forEachIndexed { index, t ->
                var focused by remember { mutableStateOf(false) }
                val active = index == selected
                TvClickableSurface(
                    onClick = { selected = index },
                    shape = ClickableSurfaceDefaults.shape(BeoutShapes.Small),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = if (active) AppColors.BrandMuted else Color.Transparent,
                        focusedContainerColor = Color.White
                    ),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .focusRequester(tabRequesters[index])
                        .onFocusChanged {
                            focused = it.isFocused
                            if (it.isFocused) selected = index
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val ink = when {
                            focused -> AppColors.Canvas
                            active -> AppColors.BrandStrong
                            else -> AppColors.TextSecondary
                        }
                        Icon(t.icon, contentDescription = null, tint = ink, modifier = Modifier.size(22.dp))
                        Text(t.label, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RibbonMark(height = 22.dp)
                Text(tab.label, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            tab.actions.forEach { action -> PanelRow(action) }

            if (tab.subtitleStyle) {
                PanelLabel(stringResource(R.string.settings_subtitle_size))
                ChoiceRow(
                    items = subtitleSizeOptions().map { it.label(context) to (kotlin.math.abs(it.scale - subtitleScale) < 0.01f) },
                    onPick = { index -> onSubtitleScale(subtitleSizeOptions()[index].scale) }
                )
                PanelLabel(stringResource(R.string.settings_subtitle_text_color))
                val colors = subtitleTextColorOptions(context)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { option -> ColorDot(Color(option.colorArgb), option.colorArgb == subtitleColor) { onSubtitleColor(option.colorArgb) } }
                }
                PanelLabel(stringResource(R.string.settings_subtitle_background))
                val backgrounds = subtitleBackgroundColorOptions(context)
                ChoiceRow(
                    items = backgrounds.map { it.label to (it.colorArgb == subtitleBackground) },
                    onPick = { index -> onSubtitleBackground(backgrounds[index].colorArgb) }
                )
            }
        }
    }
}

@Composable
private fun PanelLabel(text: String) {
    Text(text, color = AppColors.TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
}

@Composable
private fun PanelRow(action: BeoutPanelAction) {
    var focused by remember { mutableStateOf(false) }
    TvClickableSurface(
        onClick = action.onClick,
        shape = ClickableSurfaceDefaults.shape(BeoutShapes.Small),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.White.copy(alpha = 0.04f),
            focusedContainerColor = Color.White
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                action.label,
                color = if (focused) AppColors.Canvas else Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            action.value?.let {
                Text(it, color = if (focused) AppColors.BrandViolet else AppColors.TextSecondary, fontSize = 13.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ChoiceRow(items: List<Pair<String, Boolean>>, onPick: (Int) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEachIndexed { index, (label, chosen) ->
            var focused by remember { mutableStateOf(false) }
            TvClickableSurface(
                onClick = { onPick(index) },
                shape = ClickableSurfaceDefaults.shape(BeoutShapes.Small),
                colors = ClickableSurfaceDefaults.colors(
                    containerColor = if (chosen) AppColors.TextPrimary else Color.White.copy(alpha = 0.08f),
                    focusedContainerColor = Color.White
                ),
                border = ClickableSurfaceDefaults.border(
                    focusedBorder = androidx.tv.material3.Border(
                        androidx.compose.foundation.BorderStroke(2.dp, AppColors.FocusRing),
                        shape = BeoutShapes.Small
                    )
                ),
                scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focused = it.isFocused }
            ) {
                Box(Modifier.fillMaxWidth().padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                    Text(
                        label,
                        color = if (chosen || focused) AppColors.Canvas else Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorDot(color: Color, chosen: Boolean, onClick: () -> Unit) {
    TvClickableSurface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(CircleShape),
        colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent, focusedContainerColor = Color.Transparent),
        border = ClickableSurfaceDefaults.border(
            border = androidx.tv.material3.Border(
                androidx.compose.foundation.BorderStroke(if (chosen) 2.dp else 0.dp, AppColors.BrandFuchsia),
                shape = CircleShape
            ),
            focusedBorder = androidx.tv.material3.Border(
                androidx.compose.foundation.BorderStroke(3.dp, Color.White),
                shape = CircleShape
            )
        ),
        modifier = Modifier.size(40.dp)
    ) {
        Box(Modifier.fillMaxWidth().fillMaxHeight().padding(5.dp).background(color, CircleShape).border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape))
    }
}
