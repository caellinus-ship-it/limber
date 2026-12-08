package dev.limber.ui.screens

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CreditSectionsTest {

    private val credits = File("src/commonMain/composeResources/files/credits.md").readText()

    @Test
    fun titledSectionsComeFromTheShortLeadLines() {
        val titles = creditSections(credits).map { it.title }
        assertNull(titles.first(), "Limber's own notice leads, untitled")
        assertEquals(listOf("YogaBase", "Muscle illustrations", "Lumen"), titles.drop(1))
    }

    @Test
    fun noWordOfTheNoticesIsDropped() {
        // The licenses must reach the screen whole: every word of the file, in order.
        val shown = creditSections(credits).flatMap { listOfNotNull(it.title) + it.paragraphs }
        assertEquals(words(credits), words(shown.joinToString(" ")))
    }

    @Test
    fun aOneLineParagraphIsBodyNotATitle() {
        val sections = creditSections("Heading\nBody text.\n\nCopyright 2025 Someone\n\nMore.")
        assertEquals(listOf(CreditSection("Heading", listOf("Body text.", "Copyright 2025 Someone", "More."))), sections)
    }

    private fun words(text: String) = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
}
