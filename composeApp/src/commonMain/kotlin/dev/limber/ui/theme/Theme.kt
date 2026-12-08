package dev.limber.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.limber.core.theme.Palette

// Limber's palette (spec §7). Dark by default; the light scheme is unfinished and unused for now.
val Primary = Color(Palette.BODY_HIGHLIGHT)
private val OnPrimary = Color.White
val PrimaryContainer = Color(0xFF4A1414)
val OnPrimaryContainer = Color(0xFFF6D4D4)

val ErrorRed = Color(0xFFB00020)

/** The four palette colors for screens that draw marks (muscle map, history, charts). */
data class LimberColors(
    val body: Color,
    val bodyHighlight: Color,
    val tight: Color,
    val sore: Color,
    val pain: Color,
)

val DefaultLimberColors = LimberColors(
    body = Color(Palette.BODY),
    bodyHighlight = Color(Palette.BODY_HIGHLIGHT),
    tight = Color(Palette.TIGHT),
    sore = Color(Palette.SORE),
    pain = Color(Palette.PAIN),
)

val LocalLimberColors = staticCompositionLocalOf { DefaultLimberColors }

internal val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = Color(0xFFF6D4D4),
    onPrimaryContainer = Color(0xFF4A1414),
    secondary = Color(Palette.BODY),
    onSecondary = Color.White,
    error = ErrorRed,
    onError = Color.White,
)

// Every role is set explicitly: anything left out falls back to Material's baseline purple.
// Surfaces are warm charcoal, a breath of red in the grey; tinted roles stay in the sinew-red family.
internal val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    inversePrimary = Color(Palette.BODY),
    secondary = Color(Palette.BODY),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3D2627),
    onSecondaryContainer = Color(0xFFF6D4D4),
    tertiary = Color(Palette.BODY_HIGHLIGHT),
    onTertiary = Color.White,
    tertiaryContainer = PrimaryContainer,
    onTertiaryContainer = OnPrimaryContainer,
    background = Color(0xFF110E0E),
    onBackground = Color(0xFFF0EBEA),
    surface = Color(0xFF110E0E),
    onSurface = Color(0xFFF0EBEA),
    surfaceVariant = Color(0xFF282323),
    onSurfaceVariant = Color(0xFFBDB5B4),
    surfaceTint = Primary,
    surfaceContainerLowest = Color(0xFF0B0909),
    surfaceContainerLow = Color(0xFF171313),
    surfaceContainer = Color(0xFF1D1919),
    surfaceContainerHigh = Color(0xFF262121),
    surfaceContainerHighest = Color(0xFF312B2B),
    outline = Color(0xFF8F8685),
    outlineVariant = Color(0xFF3E3636),
    error = ErrorRed,
    onError = Color.White,
)

// One family, weight and size doing the work. Big numbers use tabular figures (see [TimerStyle]) so
// a ticking clock doesn't jitter; headlines are drawn a little tighter, body text a little looser.
private fun style(weight: Int, size: Int, line: Int, tracking: Float = 0f) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight(weight),
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
)

private val AppTypography = Typography(
    displayLarge = style(300, 57, 64, -0.5f),
    displayMedium = style(300, 45, 52, -0.25f),
    displaySmall = style(500, 36, 44),
    headlineLarge = style(700, 32, 40, -0.5f),
    headlineMedium = style(700, 28, 36, -0.25f),
    headlineSmall = style(700, 24, 32, -0.25f),
    titleLarge = style(700, 22, 28, -0.15f),
    titleMedium = style(600, 16, 24, 0.1f),
    titleSmall = style(600, 14, 20, 0.1f),
    bodyLarge = style(400, 16, 24, 0.15f),
    bodyMedium = style(400, 14, 20, 0.2f),
    bodySmall = style(400, 12, 16, 0.3f),
    labelLarge = style(600, 14, 20, 0.2f),
    labelMedium = style(600, 12, 16, 0.4f),
    labelSmall = style(600, 11, 16, 0.5f),
)

/** The session clock: big, bold and tabular, so digits keep their place as they tick. */
val TimerStyle = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.W700,
    fontSize = 64.sp,
    lineHeight = 68.sp,
    letterSpacing = (-1).sp,
    fontFeatureSettings = "tnum",
)

private val AppShapes = androidx.compose.material3.Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = Shapes.small,
    medium = Shapes.medium,
    large = Shapes.large,
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LimberTheme(
    colorScheme: ColorScheme = DarkColorScheme,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLimberColors provides DefaultLimberColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
