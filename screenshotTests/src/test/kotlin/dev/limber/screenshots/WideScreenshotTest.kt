package dev.limber.screenshots

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import dev.limber.ui.screens.MainMenuScreen
import dev.limber.ui.screens.MuscleMapScreen
import dev.limber.ui.theme.LimberTheme
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.setResourceReaderAndroidContext
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** A wide, landscape window, the shape the desktop app usually runs in. */
class WideScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_C,
        showSystemUi = false,
        maxPercentDifference = 0.1,
    )

    @OptIn(ExperimentalResourceApi::class)
    @Before
    fun setup() {
        setResourceReaderAndroidContext(paparazzi.context)
    }

    @Test
    fun mainMenuWide() {
        paparazzi.unsafeUpdateConfig(theme = "android:Theme.Material.NoActionBar")
        paparazzi.snapshot {
            // As in ScreenshotTest: entrance animations start finished in inspection mode.
            CompositionLocalProvider(LocalInspectionMode provides true) {
                LimberTheme {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        MainMenuScreen(
                            streak = 5,
                            categories = sampleCategories,
                            poses = samplePoses,
                            completedCategoryIds = setOf(1),
                            onCategoryClick = {},
                        )
                    }
                }
            }
        }
    }

    @Test
    fun muscleMapScreenWide() {
        paparazzi.unsafeUpdateConfig(theme = "android:Theme.Material.NoActionBar")
        paparazzi.snapshot {
            LimberTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MuscleMapScreen(state = markedMapState(), onBack = {})
                }
            }
        }
    }
}
