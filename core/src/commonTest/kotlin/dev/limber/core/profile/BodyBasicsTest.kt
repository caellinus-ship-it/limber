package dev.limber.core.profile

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BodyBasicsTest {

    @Test
    fun blankIsBlank() {
        assertEquals(Parsed.Blank, BodyInput.heightCm("  "))
        assertEquals(Parsed.Blank, BodyInput.heightFeetInches("", ""))
        assertEquals(Parsed.Blank, BodyInput.weight("", Units.METRIC))
        assertEquals(Parsed.Blank, BodyInput.birthYear("", 2026))
    }

    @Test
    fun heightCmInRange() = assertEquals(Parsed.Ok(180), BodyInput.heightCm("180"))

    @Test
    fun heightCmOutOfRange() {
        assertEquals(Parsed.Invalid, BodyInput.heightCm("300"))
        assertEquals(Parsed.Invalid, BodyInput.heightCm("50"))
    }

    @Test
    fun heightNotANumber() = assertEquals(Parsed.Invalid, BodyInput.heightCm("tall"))

    @Test
    fun feetInchesConverts() {
        assertEquals(Parsed.Ok(180), BodyInput.heightFeetInches("5", "11"))
        assertEquals(Parsed.Ok(183), BodyInput.heightFeetInches("6", ""))
    }

    @Test
    fun inchesOver11AreInvalid() {
        assertEquals(Parsed.Invalid, BodyInput.heightFeetInches("5", "12"))
        assertEquals(Parsed.Invalid, BodyInput.heightFeetInches("", "7"))
    }

    @Test
    fun weightPoundsConvertsToKg() {
        val kg = (BodyInput.weight("165", Units.IMPERIAL) as Parsed.Ok).value
        assertTrue(kg in 74.7..74.9, "was $kg")
    }

    @Test
    fun weightAcceptsDecimalComma() = assertEquals(Parsed.Ok(70.5), BodyInput.weight("70,5", Units.METRIC))

    @Test
    fun weightOutOfRange() = assertEquals(Parsed.Invalid, BodyInput.weight("5", Units.METRIC))

    @Test
    fun ageBecomesBirthYear() {
        assertEquals(Parsed.Ok(2010), BodyInput.birthYear("16", 2026))
        assertEquals(16, BodyBasics(birthYear = 2010).ageIn(2026))
    }

    @Test
    fun ageOutOfRange() {
        assertEquals(Parsed.Invalid, BodyInput.birthYear("3", 2026))
        assertEquals(Parsed.Invalid, BodyInput.birthYear("16.5", 2026))
    }

    @Test
    fun feetInchesOfCm() {
        assertEquals(5 to 11, BodyInput.feetInches(180))
        assertEquals(6 to 0, BodyInput.feetInches(183))
    }

    @Test
    fun poundsOfKg() = assertEquals(165, BodyInput.pounds(74.8))

    @Test
    fun displayKgDropsATrailingZero() {
        assertEquals("70", BodyInput.displayKg(70.0))
        assertEquals("70.5", BodyInput.displayKg(70.5))
        assertEquals("74.8", BodyInput.displayKg(74.84))
    }
}
