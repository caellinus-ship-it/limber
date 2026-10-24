package dev.limber.ui.theme

import androidx.compose.ui.graphics.Color
import dev.limber.core.theme.Palette
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
