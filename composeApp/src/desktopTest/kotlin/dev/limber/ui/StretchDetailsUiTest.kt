package dev.limber.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import dev.limber.data.StretchRepository
import dev.limber.ui.components.StretchDetails
import dev.limber.ui.components.orList
import dev.limber.ui.theme.LimberTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class StretchDetailsUiTest {

    // Still figures: a looping animation never lets the test go idle.
    private val poses = StretchRepository().poses()

    @Test
    fun showsHowWhatItWorksAndWhatItNeeds() = runComposeUiTest {
        val pose = poses.first { it.stretchId == "standing_hamstring" }
        setContent { LimberTheme { StretchDetails(pose, animate = false) } }
        onNodeWithText("Standing hamstring stretch").assertIsDisplayed()
        onNodeWithText("Hold 30 s each side").assertIsDisplayed()
        onNodeWithText(pose.description).performScrollTo().assertIsDisplayed()
        onNodeWithText("Hamstrings").performScrollTo().assertIsDisplayed()
        onNodeWithText("One of: step, chair, couch or bed").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun movingStretchWithNoKitSaysSo() = runComposeUiTest {
        val pose = poses.first { it.stretchId == "arm_circles" }
        setContent { LimberTheme { StretchDetails(pose, animate = false) } }
        onNodeWithText("Move for 30 s").assertIsDisplayed()
        onNodeWithText("Nothing but you").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun orListReadsLikeASentence() {
        assertEquals("", orList(emptyList()))
        assertEquals("wall", orList(listOf("wall")))
        assertEquals("strap or towel", orList(listOf("strap", "towel")))
        assertEquals("step, chair or bed", orList(listOf("step", "chair", "bed")))
    }
}
