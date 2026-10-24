package dev.limber.ui.theme

import androidx.compose.ui.graphics.Color
import dev.limber.core.theme.Palette
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThemeTest {

    @Test
    fun darkSchemeLeadsWithTheSinewRed() {
        assertEquals(Color(Palette.BODY_HIGHLIGHT), DarkColorScheme.primary)
    }

    @Test
    fun markColorsComeFromThePalette() {
        val colors = DefaultLimberColors
        assertEquals(Color(Palette.BODY), colors.body)
        assertEquals(Color(Palette.BODY_HIGHLIGHT), colors.bodyHighlight)
        assertEquals(Color(Palette.TIGHT), colors.tight)
        assertEquals(Color(Palette.SORE), colors.sore)
        assertEquals(Color(Palette.PAIN), colors.pain)
    }

    @Test
    fun noRoleFallsBackToMaterialPurple() {
        // Every tinted role must sit in the sinew-red family; error is the only other hue allowed.
        val s = DarkColorScheme
        val roles = mapOf(
            "primary" to s.primary, "primaryContainer" to s.primaryContainer,
            "secondary" to s.secondary, "secondaryContainer" to s.secondaryContainer,
            "tertiary" to s.tertiary, "tertiaryContainer" to s.tertiaryContainer,
            "surfaceTint" to s.surfaceTint, "inversePrimary" to s.inversePrimary,
            "outline" to s.outline, "outlineVariant" to s.outlineVariant,
            "surface" to s.surface, "surfaceVariant" to s.surfaceVariant,
            "surfaceContainer" to s.surfaceContainer, "surfaceContainerHigh" to s.surfaceContainerHigh,
            "surfaceContainerHighest" to s.surfaceContainerHighest, "surfaceContainerLow" to s.surfaceContainerLow,
            "surfaceContainerLowest" to s.surfaceContainerLowest, "background" to s.background,
        )
        val offRoles = roles.filter { (_, c) -> saturation(c) > 0.12f && !isRed(hue(c)) }.keys
        assertTrue(offRoles.isEmpty(), "roles outside the palette: $offRoles")
    }

    private fun isRed(hue: Float) = hue <= 20f || hue >= 340f

    private fun hue(c: Color): Float {
        val max = maxOf(c.red, c.green, c.blue)
        val min = minOf(c.red, c.green, c.blue)
        val d = max - min
        if (d == 0f) return 0f
        val h = when (max) {
            c.red -> ((c.green - c.blue) / d) % 6f
            c.green -> (c.blue - c.red) / d + 2f
            else -> (c.red - c.green) / d + 4f
        }
        return ((h * 60f) + 360f) % 360f
    }

    private fun saturation(c: Color): Float {
        val max = maxOf(c.red, c.green, c.blue)
        val min = minOf(c.red, c.green, c.blue)
        val l = (max + min) / 2f
        return if (max == min) 0f else (max - min) / (1f - kotlin.math.abs(2f * l - 1f))
    }
}
