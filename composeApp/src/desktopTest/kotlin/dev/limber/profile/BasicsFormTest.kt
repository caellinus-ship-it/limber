package dev.limber.profile

import dev.limber.core.profile.BodyBasics
import dev.limber.core.profile.Sex
import dev.limber.core.profile.Units
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BasicsFormTest {

    private val saved = BodyBasics(heightCm = 180, weightKg = 74.84, birthYear = 2010, sex = Sex.MALE)

    @Test
    fun startsFromSavedValues() {
        val form = BasicsForm(saved, Units.IMPERIAL, thisYear = 2026)
        assertEquals("5", form.heightFeet)
        assertEquals("11", form.heightInches)
        assertEquals("165", form.weight)
        assertEquals("16", form.age)
        assertEquals(Sex.MALE, form.sex)
    }

    @Test
    fun switchingUnitsConverts() {
        val form = BasicsForm(saved, Units.IMPERIAL, thisYear = 2026)
        form.switchUnits(Units.METRIC)
        assertEquals("180", form.heightCm)
        assertEquals("74.8", form.weight)
        form.weight = "80"
        form.switchUnits(Units.IMPERIAL)
        assertEquals("176", form.weight)
    }

    @Test
    fun invalidHeightBlocks() {
        val form = BasicsForm(BodyBasics(), Units.METRIC, thisYear = 2026)
        form.heightCm = "1000"
        assertEquals(setOf(BasicsField.HEIGHT), form.errors)
        assertNull(form.result())
    }

    @Test
    fun blankIsFine() {
        val form = BasicsForm(BodyBasics(), Units.METRIC, thisYear = 2026)
        assertTrue(form.errors.isEmpty())
        assertEquals(BodyBasics(), form.result())
    }

    @Test
    fun resultReadsEveryField() {
        val form = BasicsForm(BodyBasics(), Units.METRIC, thisYear = 2026)
        form.heightCm = "170"
        form.weight = "60"
        form.age = "15"
        form.sex = Sex.FEMALE
        assertEquals(BodyBasics(170, 60.0, 2011, Sex.FEMALE), form.result())
    }

    @Test
    fun switchingUnitsBackAndForthKeepsTheSavedValues() {
        val form = BasicsForm(BodyBasics(heightCm = 171, weightKg = 70.0), Units.METRIC, thisYear = 2026)
        form.switchUnits(Units.IMPERIAL)
        form.switchUnits(Units.METRIC)
        assertEquals(BodyBasics(heightCm = 171, weightKg = 70.0), form.result())
    }

    @Test
    fun untouchedImperialFieldsKeepTheSavedValues() {
        val form = BasicsForm(BodyBasics(heightCm = 171, weightKg = 70.0), Units.IMPERIAL, thisYear = 2026)
        assertEquals("7", form.heightInches)
        assertEquals("154", form.weight)
        assertEquals(BodyBasics(heightCm = 171, weightKg = 70.0), form.result())
    }

    @Test
    fun anEditedFieldIsReadFromTheText() {
        val form = BasicsForm(BodyBasics(heightCm = 171, weightKg = 70.0), Units.IMPERIAL, thisYear = 2026)
        form.heightInches = "8"
        form.weight = "160"
        val result = form.result()!!
        assertEquals(173, result.heightCm)
        assertEquals(160, dev.limber.core.profile.BodyInput.pounds(result.weightKg!!))
    }
}
