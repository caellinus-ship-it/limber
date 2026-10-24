package dev.limber.ui.theme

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

internal val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Color(Palette.BODY),
    onSecondary = Color.White,
    background = Color(0xFF0E0F12),
    onBackground = Color(0xFFE8E8EA),
    surface = Color(0xFF0E0F12),
    onSurface = Color(0xFFE8E8EA),
    surfaceVariant = Color(0xFF24262C),
    onSurfaceVariant = Color(0xFFB4B6BC),
    surfaceContainer = Color(0xFF1A1B20),
    surfaceContainerHigh = Color(0xFF24262C),
    error = ErrorRed,
    onError = Color.White,
)

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W100,
        fontSize = 57.sp,
        lineHeight = 64.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W100,
        fontSize = 45.sp,
        lineHeight = 52.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.W500,
        fontSize = 36.sp,
        lineHeight = 44.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W700,
        fontSize = 32.sp,
        lineHeight = 40.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W700,
        fontSize = 28.sp,
        lineHeight = 36.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W700,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W700,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.W700,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W200,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W800,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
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
            content = content,
        )
    }
}
