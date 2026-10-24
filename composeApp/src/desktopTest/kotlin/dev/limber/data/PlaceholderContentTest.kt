package dev.limber.data

import dev.limber.core.copy.Jargon
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlaceholderContentTest {

    // Same decoder settings as YogaRepository.
    private val json = Json { ignoreUnknownKeys = true }

    // Gradle runs tests from the module directory.
    private fun read(name: String): String = File("src/commonMain/composeResources/files/$name").readText()

    private val poses: List<Pose> by lazy { json.decodeFromString(read("poses.json")) }
    private val categories: List<SessionCategory> by lazy { json.decodeFromString(read("categories.json")) }

    @Test
    fun placeholderStretchesLoad() {
        assertEquals(listOf(1, 2, 3), poses.map { it.id })
        assertEquals(listOf(true, false, true), poses.map { it.hasTwoSides })
        assertEquals(1, categories.size)
        assertEquals(listOf(1, 2, 3), categories.single().poses)
    }

    @Test
    fun placeholderCopyHasNoJargon() {
        val copy = poses.flatMap { listOf(it.name, it.description) } +
            categories.flatMap { listOf(it.categoryName, it.categoryDescription) }
        val offenders = copy.filter { Jargon.find(it).isNotEmpty() }
        assertTrue(offenders.isEmpty(), "jargon in: $offenders")
    }
}
