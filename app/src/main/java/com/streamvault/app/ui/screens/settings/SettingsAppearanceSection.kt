package com.streamvault.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Text
import com.streamvault.app.R
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.design.BeoutShapes
import com.streamvault.app.ui.design.BeoutTheme
import com.streamvault.app.ui.interaction.TvClickableSurface

/** beOUT 1.8.2: Settings › Appearance — the app colour and the background, applied at once. */
internal fun LazyListScope.settingsAppearanceSection() {
    item(key = "beout_appearance") {
        AppearanceBlock()
    }
}

@Composable
private fun AppearanceBlock() {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsSectionHeader(
            title = stringResource(R.string.beout_settings_appearance),
            subtitle = stringResource(R.string.beout_settings_appearance_hint)
        )
        Text(stringResource(R.string.beout_settings_accent), color = AppColors.TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BeoutTheme.accents.forEach { accent ->
                val chosen = BeoutTheme.accent.id == accent.id
                TvClickableSurface(
                    onClick = { BeoutTheme.setAccent(context, accent.id) },
                    shape = ClickableSurfaceDefaults.shape(CircleShape),
                    colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent, focusedContainerColor = Color.Transparent),
                    border = ClickableSurfaceDefaults.border(
                        border = androidx.tv.material3.Border(
                            androidx.compose.foundation.BorderStroke(if (chosen) 3.dp else 0.dp, Color.White),
                            shape = CircleShape
                        ),
                        focusedBorder = androidx.tv.material3.Border(
                            androidx.compose.foundation.BorderStroke(3.dp, AppColors.FocusRing),
                            shape = CircleShape
                        )
                    ),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                            .background(Brush.linearGradient(listOf(accent.violet, accent.fuchsia)), CircleShape)
                    )
                }
            }
        }
        Text(stringResource(R.string.beout_settings_ground), color = AppColors.TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BeoutTheme.grounds.forEach { ground ->
                val chosen = BeoutTheme.ground.id == ground.id
                val label = when (ground.id) {
                    "night" -> stringResource(R.string.beout_ground_night)
                    "black" -> stringResource(R.string.beout_ground_black)
                    "royal" -> "beOUT"
                    else -> stringResource(R.string.beout_ground_warm)
                }
                TvClickableSurface(
                    onClick = { BeoutTheme.setGround(context, ground.id) },
                    shape = ClickableSurfaceDefaults.shape(BeoutShapes.Small),
                    colors = ClickableSurfaceDefaults.colors(containerColor = ground.canvas, focusedContainerColor = ground.canvas),
                    border = ClickableSurfaceDefaults.border(
                        border = androidx.tv.material3.Border(
                            androidx.compose.foundation.BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) AppColors.BrandFuchsia else Color.White.copy(alpha = 0.14f)),
                            shape = BeoutShapes.Small
                        ),
                        focusedBorder = androidx.tv.material3.Border(
                            androidx.compose.foundation.BorderStroke(3.dp, AppColors.FocusRing),
                            shape = BeoutShapes.Small
                        )
                    ),
                    modifier = Modifier.width(150.dp).height(78.dp)
                ) {
                    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.size(width = 30.dp, height = 10.dp).background(ground.surfaceElevated, BeoutShapes.Small))
                            Box(Modifier.size(width = 18.dp, height = 10.dp).background(ground.emphasis, BeoutShapes.Small))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = Color.White, fontSize = 13.sp, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
