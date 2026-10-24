package dev.limber.ui.screens

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** The in-app credits are the only copy of the notices that ships inside the binaries. */
class CreditsTextTest {

    private val credits = File("src/commonMain/composeResources/files/credits.md").readText()

    @Test
    fun includesYogaBasesMitLicenseText() {
        // MIT requires its notice "in all copies or substantial portions of the Software".
        assertTrue("Copyright 2025 Simon Schubert" in credits)
        assertTrue("Permission is hereby granted, free of charge" in credits)
        assertTrue("THE SOFTWARE IS PROVIDED" in credits)
    }

    @Test
    fun carriesTheAgplAppropriateLegalNotices() {
        // AGPL §5(d): no-warranty statement and where to find the license and source.
        assertTrue("WITHOUT ANY WARRANTY" in credits)
        assertTrue("gnu.org/licenses/agpl-3.0" in credits)
        assertTrue("source code" in credits.lowercase())
    }

    @Test
    fun creditsTheMuscleArt() {
        assertTrue("Ryan Graves" in credits && "CC BY 4.0" in credits)
    }
}
