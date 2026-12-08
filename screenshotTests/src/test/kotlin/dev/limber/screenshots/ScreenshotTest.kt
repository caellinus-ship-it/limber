package dev.limber.screenshots

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import dev.limber.core.body.BodyAreas
import dev.limber.core.body.Mark
import dev.limber.core.body.Marks
import dev.limber.core.body.Region
import dev.limber.core.body.Side
import dev.limber.core.map.MuscleArt
import dev.limber.map.MapScene
import dev.limber.map.MuscleMapCanvas
import dev.limber.core.stretch.StretchLibrary
import dev.limber.figure.StretchFigure
import dev.limber.ui.screens.CreditsScreen
import dev.limber.ui.screens.MuscleMapScreen
import dev.limber.ui.screens.FinishScreen
import dev.limber.ui.screens.MainMenuScreen
import dev.limber.ui.screens.PracticeScreen
import dev.limber.ui.theme.LimberTheme
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.setResourceReaderAndroidContext
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File

class ScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_9A.copy(softButtons = false),
        showSystemUi = true,
        maxPercentDifference = 0.1,
    )

    @OptIn(ExperimentalResourceApi::class)
    @Before
    fun setup() {
        setResourceReaderAndroidContext(paparazzi.context)
    }

    private fun snap(content: @Composable () -> Unit) {
        paparazzi.unsafeUpdateConfig(theme = "android:Theme.Material.NoActionBar")
        paparazzi.snapshot {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                LimberTheme {
                    // Same background surface App() draws, so screens render as they do in the app.
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 24.dp, bottom = 24.dp),
                        ) {
                            content()
                        }
                    }
                }
            }
        }
    }

    @Test
    fun mainMenu() {
        snap {
            MainMenuScreen(
                streak = 5,
                doneToday = true,
                categories = sampleCategories,
                poses = samplePoses,
                completedCategoryIds = setOf(1),
                onCategoryClick = {},
            )
        }
    }

    @Test
    fun practiceIntro() {
        snap {
            PracticeScreen(
                category = practiceCategory,
                poses = practicePoses,
                state = introState(),
                onSkipIntro = {},
                onTogglePause = {},
                onToggleVoice = {},
                onBack = {},
                onFinished = {},
            )
        }
    }

    @Test
    fun practiceHolding() {
        snap {
            PracticeScreen(
                category = practiceCategory,
                poses = practicePoses,
                state = holdingState(poseIndex = 0, secondsRemaining = 22, totalSeconds = 30, progress = 0.1f),
                onSkipIntro = {},
                onTogglePause = {},
                onToggleVoice = {},
                onBack = {},
                onFinished = {},
            )
        }
    }

    @Test
    fun practiceHoldingSecondSide() {
        snap {
            PracticeScreen(
                category = practiceCategory,
                poses = practicePoses,
                state = holdingState(
                    poseIndex = 1,
                    secondsRemaining = 12,
                    totalSeconds = 30,
                    sideSwitched = true,
                    progress = 0.86f,
                ),
                onSkipIntro = {},
                onTogglePause = {},
                onToggleVoice = {},
                onBack = {},
                onFinished = {},
            )
        }
    }

    @Test
    fun finish() {
        snap {
            FinishScreen(
                category = practiceCategory,
                streak = 6,
                onRestart = {},
                onBackToMenu = {},
                stretchCount = 6,
                minutes = 5,
            )
        }
    }

    @Test
    fun creditsScreen() {
        // The text the app bundles; Gradle runs these tests from the screenshotTests module directory.
        val credits = File("../composeApp/src/commonMain/composeResources/files/credits.md").readText()
        snap {
            CreditsScreen(text = credits, onBack = {})
        }
    }

    @Test
    fun muscleMapMarked() {
        val art = MuscleArt.parse(File("../composeApp/src/commonMain/composeResources/files/muscle_map.json").readText())
        val marks = Marks()
            .set(BodyAreas.inRegion(Region.HAMSTRINGS, Side.LEFT).map { it.id }, Mark.TIGHT)
            .set(listOf("calf_r"), Mark.PAIN)
            .set(BodyAreas.inRegion(Region.SHOULDERS, Side.LEFT).map { it.id }, Mark.SORE)
        snap {
            MuscleMapCanvas(scene = MapScene.from(art), marks = marks, viewport = null, modifier = Modifier.fillMaxSize())
        }
    }

    @Test
    fun muscleMapScreen() {
        snap { MuscleMapScreen(state = markedMapState(), onBack = {}) }
    }

    @Test
    fun stretchFigures() {
        val ids = listOf("standing_hamstring", "band_hamstring", "wall_calf", "pigeon", "standing_side_bend", "doorway_chest")
        snap {
            Column {
                ids.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth()) {
                        pair.forEach { id ->
                            StretchFigure(StretchLibrary.byId(id)!!, Modifier.weight(1f).aspectRatio(1f))
                        }
                    }
                }
            }
        }
    }
}
