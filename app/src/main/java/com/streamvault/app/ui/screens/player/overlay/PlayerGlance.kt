package com.streamvault.app.ui.screens.player.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.streamvault.app.R
import com.streamvault.app.tmdb.TitleText
import com.streamvault.app.ui.components.shell.BeoutIcons
import com.streamvault.app.ui.components.shell.RibbonMark
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.design.BeoutShapes
import com.streamvault.app.ui.screens.player.SkipIntroLogic
import com.streamvault.player.PlayerEngine
import kotlin.math.abs

/**
 * beOUT 1.8 "glance": while you seek with the remote and the controls are hidden, a slim bar shows the name,
 * the progress and how far the jump goes ("+00:30"), then fades away on its own.
 */
@Composable
fun PlayerSeekGlance(
    visible: Boolean,
    title: String,
    contentType: String,
    playerEngine: PlayerEngine,
    totalDeltaMs: Long,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 3 },
        exit = fadeOut() + slideOutVertically { it / 3 },
        modifier = modifier
    ) {
        val position by playerEngine.currentPosition.collectAsStateWithLifecycle()
        val duration by playerEngine.duration.collectAsStateWithLifecycle()
        val parts = remember(title) { TitleText.episode(title) }
        val sub = buildList {
            parts.season?.let { add(stringResource(R.string.beout_season_n, it)) }
            parts.episode?.let { add(stringResource(R.string.label_episode_full, it)) }
        }.joinToString(" · ").ifBlank {
            if (contentType == "MOVIE") stringResource(R.string.player_type_movie) else stringResource(R.string.player_type_series)
        }
        val fraction = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, AppColors.Canvas.copy(alpha = 0.92f))))
                .padding(start = 48.dp, end = 48.dp, top = 90.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RibbonMark(height = 24.dp)
                Column {
                    Text(parts.name, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(sub, color = AppColors.TextSecondary, fontSize = 14.sp)
                }
            }
            BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                val thumbX = maxWidth * fraction
                Box(Modifier.align(Alignment.BottomStart).padding(bottom = 6.dp).fillMaxWidth().height(4.dp).background(Color.White.copy(alpha = 0.18f)))
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 5.dp)
                        .width(thumbX)
                        .height(6.dp)
                        .background(Brush.horizontalGradient(listOf(AppColors.BrandViolet, AppColors.BrandFuchsia)))
                )
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (thumbX - 8.dp).coerceAtLeast(0.dp))
                        .padding(bottom = 1.dp)
                        .size(16.dp)
                        .background(Color.White, CircleShape)
                )
                if (totalDeltaMs != 0L) {
                    val sign = if (totalDeltaMs > 0) "+" else "−"
                    Text(
                        text = sign + formatDuration(abs(totalDeltaMs)) + "  ·  " + formatDuration(position),
                        color = AppColors.Canvas,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (thumbX - 70.dp).coerceIn(0.dp, (maxWidth - 160.dp).coerceAtLeast(0.dp)))
                            .background(Color.White, BeoutShapes.Small)
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDuration(position), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (duration > 0) "-" + formatDuration((duration - position).coerceAtLeast(0L)) else "",
                    color = AppColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
        }
    }
}

/** beOUT 1.8: "OK  Skip intro" in the first minutes of an episode, while the controls are hidden. */
@Composable
fun PlayerSkipIntroChip(
    contentType: String,
    playerEngine: PlayerEngine,
    alreadySkipped: Boolean,
    hidden: Boolean,
    modifier: Modifier = Modifier
) {
    if (contentType != "SERIES_EPISODE") return
    val position by playerEngine.currentPosition.collectAsStateWithLifecycle()
    val offered = !hidden && SkipIntroLogic.isOffered(contentType, position, alreadySkipped)
    AnimatedVisibility(visible = offered, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        Row(
            modifier = Modifier
                .background(AppColors.Canvas.copy(alpha = 0.78f), BeoutShapes.Button)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "OK",
                color = AppColors.Canvas,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(Color.White, BeoutShapes.Small)
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            )
            Icon(BeoutIcons.Forward10, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.beout_skip_intro), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}
