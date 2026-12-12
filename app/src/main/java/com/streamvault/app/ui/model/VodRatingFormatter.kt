package com.streamvault.app.ui.model

import java.util.Locale

fun formatVodRatingLabel(rating: Float): String {
    // beOUT: one look for every rating ("★ 7.2"); providers mix 5- and 10-point scales, so no "/5" or "/10"
    val normalizedRating = rating.coerceAtLeast(0f)
    val valueText = formatVodRatingValue(normalizedRating)
    return "\u2605 $valueText"
}

private fun formatVodRatingValue(rating: Float): String {
    val formatted = String.format(Locale.US, "%.1f", rating)
    return formatted.removeSuffix(".0")
}
