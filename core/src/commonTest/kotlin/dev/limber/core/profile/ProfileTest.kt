package dev.limber.core.profile

import dev.limber.core.body.Mark
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProfileTest {

    private val hamstringsLeft = setOf("hamstring_outer_l", "hamstring_inner_l")

    @Test
    fun avoidedInjuriesBecomeStandingPain() {
        val profile = Profile(injuries = listOf(Injury(id = "a", areaIds = hamstringsLeft, avoid = true)))
        assertEquals(hamstringsLeft, profile.avoidedAreaIds)
        assertEquals(hamstringsLeft.associateWith { Mark.PAIN }, profile.standingMarks().byArea)
    }

    @Test
    fun pastInjuryWithoutAvoidIsNotStanding() {
        val profile = Profile(injuries = listOf(Injury(id = "a", areaIds = setOf("calf_r"), current = false, avoid = false)))
        assertTrue(profile.avoidedAreaIds.isEmpty())
        assertTrue(profile.standingMarks().byArea.isEmpty())
    }

    @Test
    fun withInjuryReplacesById() {
        val profile = Profile(injuries = listOf(Injury("a", setOf("calf_r")), Injury("b", setOf("calf_l"))))
        val updated = profile.withInjury(Injury("a", setOf("glutes_l"), note = "fell"))
        assertEquals(listOf("a", "b"), updated.injuries.map { it.id })
        assertEquals("fell", updated.injuries.first().note)
    }

    @Test
    fun withInjuryAppendsNew() {
        val profile = Profile(injuries = listOf(Injury("a", setOf("calf_r"))))
        assertEquals(listOf("a", "c"), profile.withInjury(Injury("c", setOf("calf_l"))).injuries.map { it.id })
    }

    @Test
    fun withoutInjuryRemoves() {
        val profile = Profile(injuries = listOf(Injury("a", setOf("calf_r")), Injury("b", setOf("calf_l"))))
        assertEquals(listOf("b"), profile.withoutInjury("a").injuries.map { it.id })
    }

    @Test
    fun mapMarkFollowsAvoid() {
        assertEquals(Mark.PAIN, Injury("a", emptySet(), avoid = true).mapMark)
        assertEquals(Mark.SORE, Injury("a", emptySet(), avoid = false).mapMark)
    }

    @Test
    fun areaLabelsCollapseAWholeRegion() {
        assertEquals(listOf("Hamstrings (left)"), Injury("a", hamstringsLeft).areaLabels())
        assertEquals(listOf("Calf (right)", "Glutes (left)").sorted(), Injury("a", setOf("calf_r", "glutes_l")).areaLabels().sorted())
    }

    @Test
    fun newInjuriesGetDistinctIds() {
        assertNotEquals(Injury.new().id, Injury.new().id)
    }

    @Test
    fun injuryNoteLongerThanMaxIsRejected() {
        assertFailsWith<IllegalArgumentException> { Injury("a", emptySet(), note = "x".repeat(Injury.MAX_NOTE + 1)) }
    }

    @Test
    fun ageInCountsFromBirthYear() {
        assertEquals(16, BodyBasics(birthYear = 2010).ageIn(2026))
        assertNull(BodyBasics().ageIn(2026))
    }

    @Test
    fun summarizeShortensLongLists() {
        assertNull(summarize(emptyList()))
        assertEquals("A, B", summarize(listOf("A", "B")))
        assertEquals("A, B, C +2 more", summarize(listOf("A", "B", "C", "D", "E")))
    }
}
