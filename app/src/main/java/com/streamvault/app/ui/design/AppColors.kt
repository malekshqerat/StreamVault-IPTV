package com.streamvault.app.ui.design

// beOUT Signature: warm black, the logo's violet-to-fuchsia ribbon, and gold for ratings and LIVE.

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppColors {
    val Canvas: Color get() = BeoutTheme.ground.canvas
    val CanvasElevated: Color get() = BeoutTheme.ground.elevated
    val Surface: Color get() = BeoutTheme.ground.surface
    val SurfaceElevated: Color get() = BeoutTheme.ground.surfaceElevated
    val SurfaceEmphasis: Color get() = BeoutTheme.ground.emphasis
    val SurfaceAccent: Color get() = BeoutTheme.ground.accent

    /** Middle of the logo ribbon (between violet #8B5CF6 and fuchsia #E879F9). */
    val Brand: Color get() = androidx.compose.ui.graphics.lerp(BrandViolet, BrandFuchsia, 0.55f)
    val BrandMuted: Color get() = BrandFuchsia.copy(alpha = 0.2f)
    val BrandStrong: Color get() = androidx.compose.ui.graphics.lerp(BrandFuchsia, Color.White, 0.4f)
    val BrandViolet: Color get() = BeoutTheme.accent.violet
    val BrandFuchsia: Color get() = BeoutTheme.accent.fuchsia
    val Focus = Color(0xFFFFFFFF)

    val TextPrimary = Color(0xFFF7F1F4)
    val TextSecondary = Color(0xFFB8ACB9)
    val TextTertiary = Color(0xFF8E8291)
    val TextDisabled = Color(0xFF5E5460)

    /** Gold: ratings, LIVE badges and 4K. */
    val Gold = Color(0xFFFFB547)
    /** Errors and destructive actions (the LIVE badge uses Gold). */
    val Live = Color(0xFFFF4B5C)
    val Success = Color(0xFF4FD39A)
    val Warning = Color(0xFFFFC766)
    val Info = Color(0xFF57C9FF)

    val Divider = Color(0x1FFFFFFF)
    val Outline = Color(0x1FFFFFFF)

    val HeroTop: Color get() = Canvas.copy(alpha = 0.75f)
    val HeroBottom: Color get() = Canvas.copy(alpha = 0.95f)

    val Glass = Color(0x0FFFFFFF)
    val GlassStrong = Color(0x9E1A1219)
    val GlassLine = Color(0x1FFFFFFF)
    /** Deep plum for glows behind the content. */
    val VioletDeep: Color get() = androidx.compose.ui.graphics.lerp(BrandViolet, Color.Black, 0.72f)

    /** The logo ribbon: violet to fuchsia. */
    val Ribbon: Brush get() = Brush.linearGradient(listOf(BrandViolet, BrandFuchsia))
    /** The focus ring: white into fuchsia into violet. */
    val FocusRing: Brush get() = Brush.linearGradient(listOf(Color.White, BrandFuchsia, BrandViolet))
}
