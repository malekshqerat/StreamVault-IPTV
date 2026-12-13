package com.streamvault.feature.playback.player.beout

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.streamvault.core.ui.design.AppColors
import com.streamvault.core.ui.interaction.TvClickableSurface
import com.streamvault.domain.model.Channel
import com.streamvault.feature.playback.R
import com.streamvault.feature.playback.player.PlayerViewModel
import java.util.Locale
import kotlin.math.abs

/**
 * beOUT: everything on screen for "sound from another channel": the channel picker, the timing bar
 * and the small "Sound: …" chip. Zapping to another channel returns to the original sound.
 */
@Composable
internal fun BeoutAudioSwapHost(
    playerViewModel: PlayerViewModel,
    currentChannel: Channel?,
    swapViewModel: BeoutAudioSwapViewModel = hiltViewModel(),
) {
    val swap by swapViewModel.state.collectAsStateWithLifecycle()
    val pickerOpen by swapViewModel.pickerOpen.collectAsStateWithLifecycle()

    LaunchedEffect(currentChannel?.id) {
        val active = swapViewModel.state.value ?: return@LaunchedEffect
        if (currentChannel == null || currentChannel.id != active.videoChannelId) swapViewModel.stop()
    }

    if (pickerOpen && currentChannel != null) {
        val channels by playerViewModel.currentChannelList.collectAsStateWithLifecycle()
        AudioSwapChannelPicker(
            channels = channels.filter { it.id != currentChannel.id },
            onPick = { audio ->
                swapViewModel.closePicker()
                swapViewModel.start(playerViewModel.playerEngine, currentChannel, audio)
            },
            onDismiss = swapViewModel::closePicker
        )
    }

    val state = swap ?: return
    if (state.showSync) {
        AudioSwapSyncDialog(
            state = state,
            onNudge = swapViewModel::nudge,
            onClose = { swapViewModel.setSyncVisible(false) }
        )
    } else {
        Box(Modifier.fillMaxSize()) {
            AudioSwapChip(
                text = stringResource(R.string.beout_swap_sound, state.audioChannelName),
                strong = true,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 28.dp, top = 22.dp)
            )
        }
    }
}

@Composable
private fun AudioSwapChannelPicker(
    channels: List<Channel>,
    onPick: (Channel) -> Unit,
    onDismiss: () -> Unit,
) {
    val first = remember { FocusRequester() }
    LaunchedEffect(channels.isNotEmpty()) {
        if (channels.isNotEmpty()) runCatching { first.requestFocus() }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier
                    .widthIn(min = 360.dp, max = 520.dp)
                    .heightIn(max = 560.dp)
                    .background(AppColors.SurfaceElevated, RoundedCornerShape(18.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    stringResource(R.string.beout_swap_pick),
                    color = AppColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(stringResource(R.string.beout_swap_note), color = AppColors.TextTertiary, fontSize = 12.sp)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(channels, key = { it.id }) { channel ->
                        TvClickableSurface(
                            onClick = { onPick(channel) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (channel == channels.first()) Modifier.focusRequester(first) else Modifier)
                        ) {
                            Text(
                                text = channel.name,
                                color = AppColors.TextPrimary,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** The bar that lines the other channel's sound up with the picture. Left/Right: 0.1 s, held: 1 s. */
@Composable
private fun AudioSwapSyncDialog(
    state: AudioSwapUiState,
    onNudge: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier
                .fillMaxSize()
                .focusRequester(focus)
                .focusable()
                .onPreviewKeyEvent { event ->
                    val native = event.nativeKeyEvent
                    if (native.action != KeyEvent.ACTION_DOWN) return@onPreviewKeyEvent false
                    val step = if (native.repeatCount > 0) AudioSwapSyncLogic.COARSE_STEP_MS else AudioSwapSyncLogic.FINE_STEP_MS
                    when (native.keyCode) {
                        KeyEvent.KEYCODE_DPAD_RIGHT -> { onNudge(step); true }
                        KeyEvent.KEYCODE_DPAD_LEFT -> { onNudge(-step); true }
                        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
                        KeyEvent.KEYCODE_BACK -> { onClose(); true }
                        else -> false
                    }
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            AudioSwapSyncBar(state)
        }
    }
}

@Composable
private fun AudioSwapSyncBar(state: AudioSwapUiState, modifier: Modifier = Modifier) {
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
            AudioSwapChip(stringResource(R.string.beout_swap_picture, state.videoChannelName), strong = false)
            AudioSwapChip(stringResource(R.string.beout_swap_sound, state.audioChannelName), strong = true)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.beout_swap_title), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.beout_swap_hint), color = AppColors.TextSecondary, fontSize = 14.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (state.offsetMs > 0) "+" else if (state.offsetMs < 0) "\u2212" else "") + seconds,
                    color = AppColors.Brand,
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

@Composable
private fun AudioSwapChip(text: String, strong: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = if (strong) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .background(
                if (strong) AppColors.Brand.copy(alpha = 0.3f) else AppColors.Canvas.copy(alpha = 0.72f),
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}
