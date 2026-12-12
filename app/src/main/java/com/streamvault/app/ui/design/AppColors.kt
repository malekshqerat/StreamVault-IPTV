package com.streamvault.app.ui.design

// beOUT Signature: warm black, the logo's violet-to-fuchsia ribbon, and gold for ratings and LIVE.

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppColors {
    val Canvas = Color(0xFF0A0708)
    val CanvasElevated = Color(0xFF120D10)
    val Surface = Color(0xFF171116)
    val SurfaceElevated = Color(0xFF1E161D)
    val SurfaceEmphasis = Color(0xFF2A1F29)
    val SurfaceAccent = Color(0xFF382837)

    /** Middle of the logo ribbon (between violet #8B5CF6 and fuchsia #E879F9). */
    val Brand = Color(0xFFC46BF8)
    val BrandMuted = Color(0x33D946EF)
    val BrandStrong = Color(0xFFF0ABFC)
    val BrandViolet = Color(0xFF8B5CF6)
    val BrandFuchsia = Color(0xFFE879F9)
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

    val HeroTop = Color(0xBF0A0708)
    val HeroBottom = Color(0xF20A0708)

    val Glass = Color(0x0FFFFFFF)
    val GlassStrong = Color(0x9E1A1219)
    val GlassLine = Color(0x1FFFFFFF)
    /** Deep plum for glows behind the content. */
    val VioletDeep = Color(0xFF3A1240)

    /** The logo ribbon: violet to fuchsia. */
    val Ribbon: Brush get() = Brush.linearGradient(listOf(BrandViolet, BrandFuchsia))
    /** The focus ring: white into fuchsia into violet. */
    val FocusRing: Brush get() = Brush.linearGradient(listOf(Color.White, BrandFuchsia, BrandViolet))
}
