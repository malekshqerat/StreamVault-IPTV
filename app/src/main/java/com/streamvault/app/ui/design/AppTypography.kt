package com.streamvault.app.ui.design

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Typography
import com.streamvault.app.R
import java.util.Locale

val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

/** beOUT Streams: one bundled font for English and Arabic (IBM Plex Sans Arabic also holds the Latin letters). */
val PlexFamily = FontFamily(
    Font(R.font.plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.plex_sans_arabic_bold, FontWeight.Bold),
    Font(R.font.plex_sans_arabic_bold, FontWeight.ExtraBold),
    Font(R.font.plex_sans_arabic_bold, FontWeight.Black)
)

/** beOUT Streams: Cairo for Arabic (it also holds Latin letters), SIL Open Font License. */
val CairoFamily = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_medium, FontWeight.Medium),
    Font(R.font.cairo_semibold, FontWeight.SemiBold),
    Font(R.font.cairo_bold, FontWeight.Bold),
    Font(R.font.cairo_bold, FontWeight.ExtraBold),
    Font(R.font.cairo_bold, FontWeight.Black)
)

@Volatile
private var headingFamily: FontFamily = CairoFamily

/**
 * The font for titles written directly in code: Cairo in Arabic, Inter in English (follows the app language).
 * Kept under its old name so every screen that used the Kufi headings now gets the common font.
 */
val KufiFamily: FontFamily
    get() = headingFamily

private val LocaleSafeSansFamily = FontFamily.SansSerif

@Composable
fun rememberAppTypography(): Typography {
    val context = LocalContext.current
    val locale = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0] ?: Locale.getDefault()
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale ?: Locale.getDefault()
        }
    }
    return remember(locale.toLanguageTag()) {
        appTypographyFor(locale)
    }
}

private fun appTypographyFor(locale: Locale): Typography {
    // beOUT: common app fonts, Cairo for Arabic and Inter for English; other languages keep the system font
    val fontFamily = when {
        locale.language.equals("ar", ignoreCase = true) -> CairoFamily
        locale.language.equals("en", ignoreCase = true) -> InterFamily
        else -> LocaleSafeSansFamily
    }
    headingFamily = fontFamily
    return createTypography(fontFamily, fontFamily)
}

private fun createTypography(fontFamily: FontFamily, headings: FontFamily = fontFamily) = Typography(
    displayLarge = TextStyle(
        fontFamily = headings,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 46.sp
    ),
    displayMedium = TextStyle(
        fontFamily = headings,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 42.sp
    ),
    displaySmall = TextStyle(
        fontFamily = headings,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = headings,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = headings,
        fontWeight = FontWeight.SemiBold,
        fontSize = 23.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = headings,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = headings,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 26.sp
    ),
    titleSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    bodySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp
    )
)
