package com.streamvault.app.ui.design

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * beOUT Signature shape: a box with its top-left corner cut on a slant, like the fold of the logo ribbon.
 * Used for cards, buttons, chips and panels instead of round corners, so the app is known at a glance.
 * The cut stays on the top-left in both directions, as the logo does.
 */
@Immutable
class BeoutCutShape(private val cut: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val c = with(density) { cut.toPx() }.coerceAtMost(size.minDimension / 2f)
        val path = Path().apply {
            moveTo(c, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            lineTo(0f, c)
            close()
        }
        return Outline.Generic(path)
    }

    override fun equals(other: Any?): Boolean = other is BeoutCutShape && other.cut == cut
    override fun hashCode(): Int = cut.hashCode()
}

/** beOUT 2 (Royal): calm rounded corners everywhere; the cut shape above is kept for the logo ribbon only. */
object BeoutShapes {
    val Card: Shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    val Button: Shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    val Small: Shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
    val Panel: Shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
}

/**
 * beOUT Signature: a band of light that crosses the focused card once, like the shine on the logo ribbon.
 * Drawn over the card's content; it runs once when the card gets the focus.
 */
@androidx.compose.runtime.Composable
fun BeoutLightSweep(modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    val progress = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(-0.4f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        progress.animateTo(1.4f, androidx.compose.animation.core.tween(durationMillis = 750, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    androidx.compose.foundation.Canvas(modifier = modifier.fillMaxSize()) {
        val x = size.width * progress.value
        val band = size.width * 0.35f
        drawRect(
            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(
                    androidx.compose.ui.graphics.Color.Transparent,
                    androidx.compose.ui.graphics.Color.White.copy(alpha = 0.26f),
                    androidx.compose.ui.graphics.Color.Transparent
                ),
                start = androidx.compose.ui.geometry.Offset(x - band, 0f),
                end = androidx.compose.ui.geometry.Offset(x + band, size.height * 0.6f)
            )
        )
    }
}

/** Font for titles written directly in code: Cairo for Arabic, Inter otherwise (follows the app language). */
val KufiFamily: androidx.compose.ui.text.font.FontFamily
    get() = if (java.util.Locale.getDefault().language == "ar") com.streamvault.core.ui.design.CairoFamily
    else com.streamvault.core.ui.design.InterFamily
