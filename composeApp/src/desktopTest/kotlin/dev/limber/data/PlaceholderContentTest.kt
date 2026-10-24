package dev.limber.data

import kotlinx.serialization.json.Json
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
