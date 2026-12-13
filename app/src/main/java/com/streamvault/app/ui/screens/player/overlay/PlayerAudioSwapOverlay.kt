package com.streamvault.app.ui.screens.player.overlay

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.streamvault.app.R
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.design.BeoutShapes
import com.streamvault.app.ui.screens.player.AudioSwapSyncLogic
import com.streamvault.app.ui.screens.player.AudioSwapUiState
import java.util.Locale
import kotlin.math.abs

/** beOUT 1.10: the bar that lines the other channel's sound up with the picture. */
@Composable
fun AudioSwapSyncBar(state: AudioSwapUiState, modifier: Modifier = Modifier) {
    val seconds = String.format(Locale.US, "%.1f", abs(state.offsetMs) / 1000f)
    val offsetLabel = when {
        state.offsetMs > 0 -> stringResource(R.string.beout_swap_later, seconds)
        state.offsetMs < 0 -> stringResource(R.string.beout_swap_earlier, seconds)
        else -> stringResource(R.string.beout_swap_in_step)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, AppColors.Canvas.copy(alpha = 0.95f))))
            .padding(start = 56.dp, end = 56.dp, top = 80.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SwapChip(stringResource(R.string.beout_swap_picture, state.videoChannelName), strong = false)
            SwapChip(stringResource(R.string.beout_swap_sound, state.audioChannelName), strong = true)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.beout_swap_title), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.beout_swap_hint), color = AppColors.TextSecondary, fontSize = 14.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (state.offsetMs > 0) "+" else if (state.offsetMs < 0) "−" else "") + seconds,
                    color = AppColors.BrandFuchsia,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(offsetLabel, color = AppColors.TextSecondary, fontSize = 13.sp)
            }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(30.dp)) {
            val fraction = (state.offsetMs + AudioSwapSyncLogic.LIMIT_MS).toFloat() / (2 * AudioSwapSyncLogic.LIMIT_MS)
            val knobX = maxWidth * fraction
            Box(Modifier.align(Alignment.CenterStart).fillMaxWidth().height(4.dp).background(Color.White.copy(alpha = 0.14f), CircleShape))
            Box(Modifier.align(Alignment.CenterStart).offset(x = maxWidth / 2 - 1.dp).width(2.dp).height(16.dp).background(Color.White.copy(alpha = 0.5f)))
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (knobX - 12.dp).coerceIn(0.dp, maxWidth - 24.dp))
                    .size(24.dp)
                    .background(Color.White, CircleShape)
            )
        }
        val status = when (state.status) {
            AudioSwapUiState.Status.CONNECTING -> stringResource(R.string.beout_swap_connecting)
            AudioSwapUiState.Status.ERROR -> stringResource(R.string.beout_swap_error)
            AudioSwapUiState.Status.PLAYING -> stringResource(R.string.beout_swap_note)
        }
        Text(
            status,
            color = if (state.status == AudioSwapUiState.Status.ERROR) AppColors.Live else AppColors.TextTertiary,
            fontSize = 12.sp
        )
    }
}

/** beOUT 1.10: a small reminder that the sound comes from another channel. */
@Composable
fun AudioSwapChip(state: AudioSwapUiState, modifier: Modifier = Modifier) {
    SwapChip(stringResource(R.string.beout_swap_sound, state.audioChannelName), strong = true, modifier = modifier)
}

@Composable
private fun SwapChip(text: String, strong: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = if (strong) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .background(if (strong) AppColors.BrandFuchsia.copy(alpha = 0.3f) else AppColors.Canvas.copy(alpha = 0.72f), BeoutShapes.Small)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}
