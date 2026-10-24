package dev.limber.data

import dev.limber.core.copy.Jargon
import dev.limber.core.stretch.StretchKind
import dev.limber.core.stretch.StretchLibrary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SampleRoutinesTest {

    private val repo = StretchRepository()

    private fun routine(name: String) = repo.categories().first { it.categoryName == name }
    private fun stretchesOf(name: String) = repo.posesForCategory(routine(name)).map { StretchLibrary.byId(it.stretchId)!! }
    private fun seconds(name: String) = repo.posesForCategory(routine(name)).sumOf { it.baseTime }

    @Test
    fun threeSampleRoutinesWithRealStretches() {
        assertEquals(listOf("Morning sampler", "Desk reset", "Wind-down"), repo.categories().map { it.categoryName })
        for (c in repo.categories()) {
            assertEquals(c.poses.size, repo.posesForCategory(c).size, "${c.categoryName} has a stretch id that doesn't resolve")
        }
    }

    @Test
    fun morningMixesMovesAndHolds() {
        val kinds = stretchesOf("Morning sampler").map { it.kind }.toSet()
        assertEquals(setOf(StretchKind.DYNAMIC, StretchKind.HOLD), kinds)
        assertTrue(seconds("Morning sampler") in 240..360, "morning ${seconds("Morning sampler")} s")
    }

    @Test
    fun deskResetIsShort() {
        assertTrue(seconds("Desk reset") <= 210, "desk reset ${seconds("Desk reset")} s")
    }

    @Test
    fun windDownIsAllHolds() {
        assertTrue(stretchesOf("Wind-down").all { it.kind == StretchKind.HOLD })
        assertTrue(seconds("Wind-down") in 360..540, "wind-down ${seconds("Wind-down")} s")
    }

    @Test
    fun twoSidedStretchesGetTimeForBothSides() {
        val pose = repo.poses().first { it.stretchId == "standing_quad" }
        assertTrue(pose.hasTwoSides)
        assertEquals(StretchLibrary.byId("standing_quad")!!.seconds * 2, pose.baseTime)
    }

    @Test
    fun routineCopyIsPlainEnglish() {
        val copy = repo.categories().flatMap { listOf(it.categoryName, it.categoryDescription) }
        assertTrue(copy.all { Jargon.find(it).isEmpty() })
    }

    @Test
    fun everyLibraryStretchIsListed() {
        assertEquals(StretchLibrary.all.map { it.id }, repo.poses().map { it.stretchId })
    }
}
