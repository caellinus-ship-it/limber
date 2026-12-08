package dev.limber.screenshots

import androidx.compose.foundation.layout.Box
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
import dev.limber.core.map.MuscleArt
import dev.limber.core.profile.Activity
import dev.limber.core.profile.BandLevel
import dev.limber.core.profile.BandStyle
import dev.limber.core.profile.Bands
import dev.limber.core.profile.BodyBasics
import dev.limber.core.profile.Equipment
import dev.limber.core.profile.FoamRoller
import dev.limber.core.profile.Goal
import dev.limber.core.profile.Injury
import dev.limber.core.profile.Profile
import dev.limber.core.profile.RollerDensity
import dev.limber.core.profile.RollerLength
import dev.limber.core.profile.Sex
import dev.limber.core.profile.Units
import dev.limber.map.MapScene
import dev.limber.profile.OnboardingState
import dev.limber.profile.ProfileDraft
import dev.limber.ui.screens.OnboardingScreen
import dev.limber.ui.screens.SettingsScreen
import dev.limber.ui.theme.LimberTheme
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.setResourceReaderAndroidContext
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File

private val scene: MapScene by lazy {
    MapScene.from(MuscleArt.parse(File("../composeApp/src/commonMain/composeResources/files/muscle_map.json").readText()))
}

private val sampleProfile = Profile(
    activities = setOf(Activity.RUNNING_XC, Activity.WRESTLING, Activity.LIFTING, Activity.DESK),
    equipment = setOf(Equipment.FOAM_ROLLER, Equipment.RESISTANCE_BANDS, Equipment.WALL, Equipment.DOORWAY),
    foamRoller = FoamRoller(length = RollerLength.LONG, density = RollerDensity.FIRM),
    bands = Bands(styles = setOf(BandStyle.LOOP), levels = setOf(BandLevel.LIGHT, BandLevel.MEDIUM)),
    basics = BodyBasics(heightCm = 175, weightKg = 63.5, birthYear = 2010, sex = Sex.FEMALE),
    units = Units.IMPERIAL,
    injuries = listOf(
        Injury("a", setOf("hamstring_outer_l", "hamstring_inner_l"), note = "Pulled it sprinting in March", avoid = true),
        Injury("b", setOf("calf_r"), current = false, surgery = true, avoid = false),
    ),
    goals = setOf(Goal.TOUCH_TOES, Goal.INJURY_PREVENTION),
)

/** Onboarding on [steps] steps past the welcome, built from [profile]. */
private fun onboardingAt(steps: Int, profile: Profile = sampleProfile) =
    OnboardingState(ProfileDraft(profile), thisYear = 2026).apply { repeat(steps) { next() } }

private fun injuryEditorState() = onboardingAt(4).apply { draft.editInjury(sampleProfile.injuries.first(), scene) }

class ProfileScreenshotTest {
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
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Box(modifier = Modifier.fillMaxSize().padding(top = 24.dp, bottom = 24.dp)) { content() }
                    }
                }
            }
        }
    }

    private fun snapOnboarding(state: OnboardingState) = snap { OnboardingScreen(state, scene, onFinish = {}, onSkip = {}) }

    @Test
    fun onboardingWelcome() = snapOnboarding(onboardingAt(0, Profile()))

    @Test
    fun onboardingActivities() = snapOnboarding(onboardingAt(1, Profile(activities = setOf(Activity.RUNNING_XC, Activity.DESK))))

    @Test
    fun onboardingEquipment() = snapOnboarding(onboardingAt(2))

    @Test
    fun onboardingAboutYou() = snapOnboarding(onboardingAt(3))

    @Test
    fun onboardingInjuries() = snapOnboarding(onboardingAt(4))

    @Test
    fun onboardingGoals() = snapOnboarding(onboardingAt(5))

    @Test
    fun injuryEditor() = snapOnboarding(injuryEditorState())

    @Test
    fun settings() = snap { SettingsScreen(sampleProfile, thisYear = 2026, onBack = {}, onOpen = {}) }
}

/** The injury editor in a wide window: map on the left, details on the right. */
class ProfileWideScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_C, showSystemUi = false, maxPercentDifference = 0.1)

    @OptIn(ExperimentalResourceApi::class)
    @Before
    fun setup() {
        setResourceReaderAndroidContext(paparazzi.context)
    }

    @Test
    fun injuryEditorWide() {
        paparazzi.unsafeUpdateConfig(theme = "android:Theme.Material.NoActionBar")
        paparazzi.snapshot {
            LimberTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    OnboardingScreen(injuryEditorState(), scene, onFinish = {}, onSkip = {})
                }
            }
        }
    }
}
