package com.streamvault.app.ui.design

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import com.streamvault.core.ui.design.AppColors

/**
 * beOUT colours used by the beOUT screens, taken from the active app palette so every theme
 * (beOUT Royal by default) keeps them in step.
 */
object BeoutColors {
    /** Deep accent: the brand colour darkened (Royal: violet). */
    val BrandViolet: Color get() = lerp(AppColors.Brand, Color.Black, 0.35f)

    /** Light accent: the brand colour itself (Royal: lilac #B87BF4). */
    val BrandFuchsia: Color get() = AppColors.Brand

    /** Ratings and 4K marks only. */
    val Gold = Color(0xFFFFC24B)
    val Glass = Color(0x0FFFFFFF)
    val GlassLine = Color(0x1FFFFFFF)
    val Ribbon: Brush get() = Brush.linearGradient(listOf(BrandViolet, BrandFuchsia))
    val FocusRing: Brush get() = SolidColor(AppColors.Focus)
}
