package dev.limber.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.limber.core.theme.Palette

/** One spacing scale for every screen, on a 4dp grid. */
object Spacing {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

/** Corner radii: chips and thumbnails, cards, hero panels. Nested shapes step down one size. */
object Radius {
    val small = 10.dp
    val medium = 16.dp
    val large = 24.dp
}

object Shapes {
    val small = RoundedCornerShape(Radius.small)
    val medium = RoundedCornerShape(Radius.medium)
    val large = RoundedCornerShape(Radius.large)
    val pill = RoundedCornerShape(percent = 50)
}

/** Durations and easings, so every screen moves the same way. */
object Motion {
    const val SHORT = 150
    const val MEDIUM = 300
    const val LONG = 500

    /** Material's emphasized-decelerate: quick out of the gate, gentle landing. */
    val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}

/** Sinew red shades for gradients: the palette's highlight and base, then a deeper edge. */
private val SinewHighlight = Color(Palette.BODY_HIGHLIGHT)
private val SinewBase = Color(Palette.BODY)
private val SinewDeep = Color(0xFF6E1A1A)
private val SinewNight = Color(0xFF2A0D0D)

object Brushes {
    /** The streak banner and other hero moments: highlight to a deep edge, lit from the top left. */
    val hero: Brush = Brush.linearGradient(
        colors = listOf(SinewHighlight, SinewBase, SinewDeep),
        start = Offset.Zero,
        end = Offset.Infinite,
    )

    /** A quieter red panel, for cards that lead somewhere (the muscle map). */
    val ember: Brush = Brush.linearGradient(
        colors = listOf(Color(0xFF5A1818), Color(0xFF3A1212), SinewNight),
        start = Offset.Zero,
        end = Offset.Infinite,
    )

    /** The progress bar fill. */
    val progress: Brush = Brush.horizontalGradient(listOf(SinewBase, SinewHighlight))

    /** Card surfaces: a touch lighter at the top, like light from above. */
    fun card(top: Color, bottom: Color): Brush = Brush.verticalGradient(listOf(top, bottom))

    /** A soft red glow behind the figure, so it sits on a stage rather than a flat box. */
    fun stage(base: Color): Brush = Brush.radialGradient(
        colors = listOf(SinewBase.copy(alpha = 0.16f), base.copy(alpha = 0f)),
    )
}
