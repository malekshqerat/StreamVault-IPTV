package com.streamvault.app.ui.design

// beOUT 2 (Royal): the website's purple. Deep navy-purple backgrounds, lilac for focus and brand,
// white text, gold only for ratings and 4K, red for LIVE.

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

    val TextPrimary = Color(0xFFF5F3FF)
    val TextSecondary = Color(0xFFC4BBDD)
    val TextTertiary = Color(0xFF8F86AD)
    val TextDisabled = Color(0xFF5A5276)

    /** Gold: ratings and 4K only. */
    val Gold = Color(0xFFFFC24B)
    /** LIVE badges, errors and destructive actions. */
    val Live = Color(0xFFFF5468)
    val Success = Color(0xFF4FD39A)
    val Warning = Color(0xFFFFC766)
    val Info = Color(0xFF57C9FF)

    val Divider = Color(0x1FFFFFFF)
    val Outline = Color(0x1FFFFFFF)

    val HeroTop: Color get() = Canvas.copy(alpha = 0.75f)
    val HeroBottom: Color get() = Canvas.copy(alpha = 0.95f)

    val Glass = Color(0x0FFFFFFF)
    val GlassStrong = Color(0x9E18132D)
    val GlassLine = Color(0x1FFFFFFF)
    /** Deep plum for glows behind the content. */
    val VioletDeep: Color get() = androidx.compose.ui.graphics.lerp(BrandViolet, Color.Black, 0.72f)

    /** The logo ribbon: violet to fuchsia. */
    val Ribbon: Brush get() = Brush.linearGradient(listOf(BrandViolet, BrandFuchsia))
    /** The focus ring: plain white, the clearest mark from the couch. */
    val FocusRing: Brush get() = androidx.compose.ui.graphics.SolidColor(Color.White)
}
