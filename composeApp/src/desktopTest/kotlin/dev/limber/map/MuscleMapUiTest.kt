package dev.limber.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import dev.limber.core.body.Mark
import dev.limber.core.body.MarkRow
import dev.limber.core.map.MuscleArt
import dev.limber.core.map.containsEvenOdd
import dev.limber.ui.screens.MuscleMapScreen
import dev.limber.ui.theme.LimberTheme
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MuscleMapUiTest {

    private val scene = MapScene.from(MuscleArt.parse(File("src/commonMain/composeResources/files/muscle_map.json").readText()))

    @Test
    fun twoQuickTapsCycleTwiceWithoutZooming() = runComposeUiTest {
        val state = MuscleMapState(scene)
        setContent { LimberTheme { MuscleMapScreen(state = state, onBack = {}) } }
        waitForIdle()
        val vp = state.viewport!!
        val shape = scene.shapes.first { it.artKey == "gastrocnemius_r" && it.bounds.left > scene.views.first().bounds.right }
        val b = shape.bounds
        val p = (1 until 20).flatMap { i -> (1 until 20).map { j -> dev.limber.core.map.Pt(b.left + b.width * i / 20, b.top + b.height * j / 20) } }
            .first { containsEvenOdd(shape.polygons, it) && scene.hitTest(it)?.id == "calf_r" }
        val tap = Offset(p.x * vp.scale + vp.offsetX, p.y * vp.scale + vp.offsetY)

        onNodeWithTag(MUSCLE_MAP_TAG).performTouchInput { click(tap) }
        mainClock.advanceTimeBy(80)
        onNodeWithTag(MUSCLE_MAP_TAG).performTouchInput { click(tap) }
        waitForIdle()

        assertEquals(Mark.SORE, state.marks.markOf("calf_r"))
        assertEquals(1f, state.viewport!!.relativeZoom)
    }

    @Test
    fun markButtonsExposeWhichOneIsSelected() = runComposeUiTest {
        val state = MuscleMapState(scene).apply { setRow(MarkRow("", Mark.TIGHT, listOf("calf_l")), Mark.TIGHT) }
        setContent { LimberTheme { MuscleMapScreen(state = state, onBack = {}) } }
        onNodeWithText("Tight").assertIsSelected()
        onNodeWithText("Sore").assertIsNotSelected()
        onNodeWithText("Pain").assertIsNotSelected()
    }
}
