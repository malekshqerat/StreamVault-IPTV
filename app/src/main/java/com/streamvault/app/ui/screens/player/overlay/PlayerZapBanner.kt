package com.streamvault.app.ui.screens.player.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.streamvault.app.R
import com.streamvault.app.ui.components.ChannelLogoBadge
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.time.LocalAppTimeFormat
import com.streamvault.app.ui.time.createTimeFormat
import com.streamvault.domain.model.Channel
import com.streamvault.domain.model.Program
import java.util.Date

/**
 * beOUT Cinema: the slim banner shown while you change channels (like a satellite receiver).
 * Number, logo and name, the programme now with its times and progress, what comes next, and the clock.
 * It takes no focus, so Up/Down keep changing channels; OK opens the full channel menu.
 */
/** A box whose far end is cut on a slant (the logo's angle); mirrored in right-to-left. */
private val SlantEndShape = object : androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        val slant = with(density) { 46.dp.toPx() }.coerceAtMost(size.width / 3f)
        val path = androidx.compose.ui.graphics.Path().apply {
            if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Ltr) {
                moveTo(0f, 0f); lineTo(size.width - slant, 0f); lineTo(size.width, size.height); lineTo(0f, size.height)
            } else {
                moveTo(slant, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height); lineTo(0f, size.height)
            }
            close()
        }
        return androidx.compose.ui.graphics.Outline.Generic(path)
    }
}

@Composable
fun ChannelZapBanner(
    channel: Channel?,
    channelNumber: Int,
    currentProgram: Program?,
    nextProgram: Program?,
    modifier: Modifier = Modifier
) {
    if (channel == null) return
    val appTimeFormat = LocalAppTimeFormat.current
    val timeFormat = remember(appTimeFormat) { appTimeFormat.createTimeFormat() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            // beOUT Signature: a ribbon across the bottom, warm black into plum, with the logo's slant on its end
            .padding(bottom = 34.dp, end = 120.dp)
            .clip(SlantEndShape)
            .background(
                Brush.horizontalGradient(
                    listOf(AppColors.Canvas.copy(alpha = 0.96f), Color(0xF21E0E22), Color(0xF2461652))
                )
            )
            .padding(start = 40.dp, end = 90.dp, top = 18.dp, bottom = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (channelNumber > 0) {
                Text(
                    text = channelNumber.toString(),
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = com.streamvault.app.ui.design.KufiFamily,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        brush = Brush.verticalGradient(listOf(AppColors.BrandStrong, AppColors.BrandViolet))
                    ),
                    maxLines = 1
                )
                Box(
                    Modifier
                        .width(2.dp)
                        .height(64.dp)
                        .background(AppColors.GlassLine)
                )
            }
            ChannelLogoBadge(
                channelName = channel.name,
                logoUrl = channel.logoUrl,
                backgroundColor = Color.White.copy(alpha = 0.92f),
                contentPadding = PaddingValues(8.dp),
                textStyle = MaterialTheme.typography.labelLarge,
                textColor = AppColors.Canvas,
                modifier = Modifier
                    .size(width = 96.dp, height = 64.dp)
                    .clip(com.streamvault.app.ui.design.BeoutShapes.Card)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = "● " + stringResource(R.string.card_live_badge),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.Canvas,
                        modifier = Modifier
                            .clip(com.streamvault.app.ui.design.BeoutShapes.Small)
                            .background(AppColors.Gold)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                if (currentProgram != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = timeFormat.format(Date(currentProgram.startTime)),
                            style = MaterialTheme.typography.labelLarge,
                            color = AppColors.TextSecondary
                        )
                        Text(
                            text = currentProgram.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    val now = System.currentTimeMillis()
                    val start = currentProgram.startTime
                    val end = currentProgram.endTime
                    if (start in 1..<end) {
                        val progress = ((now - start).toFloat() / (end - start)).coerceIn(0f, 1f)
                        Box(
                            Modifier
                                .fillMaxWidth(0.7f)
                                .height(4.dp)
                                .clip(com.streamvault.app.ui.design.BeoutShapes.Button)
                                .background(Color.White.copy(alpha = 0.14f))
                        ) {
                            Box(
                                Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progress)
                                    .background(AppColors.Brand)
                            )
                        }
                    }
                    if (nextProgram != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = timeFormat.format(Date(nextProgram.startTime)),
                                style = MaterialTheme.typography.labelLarge,
                                color = AppColors.TextTertiary
                            )
                            Text(
                                text = stringResource(R.string.player_next_label) + "  " + nextProgram.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.player_no_guide_data),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.TextTertiary,
                        maxLines = 1
                    )
                }
            }
            Text(
                text = timeFormat.format(Date()),
                fontSize = 34.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary,
                maxLines = 1
            )
        }
    }
}
