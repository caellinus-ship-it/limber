@file:OptIn(ExperimentalComposeUiApi::class, ExperimentalResourceApi::class)

package dev.limber

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.limber.audio.rememberAudioPlayer
import dev.limber.core.map.MuscleArt
import dev.limber.core.profile.Profile
import dev.limber.core.profile.ProfileRepository
import dev.limber.data.StretchRepository
import dev.limber.map.MapScene
import dev.limber.map.MuscleMapState
import dev.limber.navigation.AppNavHost
import dev.limber.navigation.Credits
import dev.limber.navigation.Finish
import dev.limber.navigation.MainMenu
import dev.limber.navigation.MuscleMapRoute
import dev.limber.navigation.Onboarding
import dev.limber.navigation.Practice
import dev.limber.navigation.ProfileSectionRoute
import dev.limber.navigation.SettingsRoute
import dev.limber.profile.OnboardingState
import dev.limber.profile.ProfileDraft
import dev.limber.profile.ProfileSection
import dev.limber.session.SessionController
import dev.limber.session.SessionPhase
import dev.limber.storage.UserStorage
import dev.limber.storage.todayLocal
import dev.limber.ui.screens.CreditsScreen
import dev.limber.ui.screens.FinishScreen
import dev.limber.ui.screens.MainMenuScreen
import dev.limber.ui.screens.MuscleMapScreen
import dev.limber.ui.screens.OnboardingScreen
import dev.limber.ui.screens.PracticeScreen
import dev.limber.ui.screens.ProfileSectionScreen
import dev.limber.ui.screens.SettingsScreen
import dev.limber.ui.screens.minutesFor
import dev.limber.ui.theme.DarkColorScheme
import dev.limber.ui.theme.LimberTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.ok
import limber.composeapp.generated.resources.profile_load_failed
import limber.composeapp.generated.resources.profile_save_failed
import limber.composeapp.generated.resources.try_again
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

@Composable
fun App(profileRepository: ProfileRepository, colorScheme: ColorScheme? = null) {
    val resolvedScheme = colorScheme
        ?: DarkColorScheme

    val repository = remember { StretchRepository() }
    val storage = remember { UserStorage() }
    val audioPlayer = rememberAudioPlayer()
    val navController = rememberNavController()
    var streak by remember { mutableStateOf(0) }
    var doneToday by remember { mutableStateOf(false) }
    var completedIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    // Re-read on launch, after a routine and on every return to the app, so a new day resets the
    // menu's ticks and a lapsed streak shows as lapsed even if the app stayed open overnight.
    fun refreshProgress() {
        streak = storage.refreshStreakOnLaunch()
        doneToday = storage.doneToday()
        completedIds = storage.completedToday()
    }
    val controller = remember(navController) {
        SessionController(
            repository,
            storage,
            audioPlayer,
            onFinished = { categoryId ->
                refreshProgress()
                navController.navigate(Finish(categoryId)) { popUpTo(MainMenu) { inclusive = false } }
            },
        )
    }
    DisposableEffect(controller) {
        onDispose { controller.dispose() }
    }

    var loaded by rememberSaveable { mutableStateOf(false) }
    var credits by remember { mutableStateOf("") }
    // Held here, not in the route, so marks survive leaving the map and coming back.
    var mapState by remember { mutableStateOf<MuscleMapState?>(null) }
    // Null until setup was finished or skipped once: then the app opens on onboarding.
    var profile by remember { mutableStateOf<Profile?>(null) }
    // Decided once from the stored profile; changing it later would rebuild the nav graph mid-flow.
    var start by remember { mutableStateOf<Any?>(null) }
    var profileLoadFailed by remember { mutableStateOf(false) }
    var profileLoadAttempt by remember { mutableStateOf(0) }
    var saving by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val thisYear = remember { todayLocal().year }

    // One save at a time, so a double tap can't save twice and navigate twice. On failure the
    // person stays where they are with what they entered, and is told.
    fun saveProfile(updated: Profile, then: () -> Unit) {
        if (saving) return
        saving = true
        scope.launch {
            try {
                withContext(Dispatchers.Default) { profileRepository.save(updated) }
                profile = updated
                then()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                saveFailed = true
            } finally {
                saving = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshProgress()
        credits = Res.readBytes("files/credits.md").decodeToString()
        loaded = true
    }

    // A failed read is not "no profile": that would reopen setup and overwrite the saved one. Offer a retry.
    LaunchedEffect(profileLoadAttempt) {
        profileLoadFailed = false
        try {
            val stored = withContext(Dispatchers.Default) { profileRepository.load() }
            profile = stored
            start = startDestination(stored)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            profileLoadFailed = true
        }
    }

    // Built off the main thread and not part of `loaded`: users who never open the map shouldn't wait for it.
    LaunchedEffect(Unit) {
        val json = Res.readBytes("files/muscle_map.json").decodeToString()
        mapState = withContext(Dispatchers.Default) { MuscleMapState(MapScene.from(MuscleArt.parse(json))) }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    val state = controller.state.value
                    if (state != null && !state.paused && state.phase !is SessionPhase.Finished) controller.togglePause()
                }
                Lifecycle.Event.ON_RESUME -> refreshProgress()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LimberTheme(colorScheme = resolvedScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                if (profileLoadFailed) {
                    ProfileLoadError(onRetry = { profileLoadAttempt++ })
                    return@Box
                }
                val startDestination = start
                if (!loaded || startDestination == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    return@Box
                }
                if (saveFailed) {
                    AlertDialog(
                        onDismissRequest = { saveFailed = false },
                        confirmButton = { TextButton(onClick = { saveFailed = false }) { Text(stringResource(Res.string.ok)) } },
                        text = { Text(stringResource(Res.string.profile_save_failed)) },
                    )
                }

                AppNavHost(
                    navController = navController,
                    startDestination = startDestination,
                ) {
                    composable<Onboarding> {
                        val state = remember { OnboardingState(ProfileDraft(Profile()), thisYear) }
                        val leave = {
                            navController.navigate(MainMenu) { popUpTo(Onboarding) { inclusive = true } }
                        }
                        OnboardingScreen(
                            state = state,
                            scene = mapState?.scene,
                            onFinish = { saveProfile(it, leave) },
                            onSkip = { saveProfile(Profile(), leave) },
                        )
                    }

                    composable<SettingsRoute> {
                        SettingsScreen(
                            profile = profile ?: Profile(),
                            thisYear = thisYear,
                            onBack = { navController.popBackStack() },
                            onOpen = { navController.navigate(ProfileSectionRoute(it.name)) },
                        )
                    }

                    composable<ProfileSectionRoute> { backStackEntry ->
                        val route: ProfileSectionRoute = backStackEntry.toRoute()
                        val section = ProfileSection.entries.firstOrNull { it.name == route.section } ?: return@composable
                        ProfileSectionScreen(
                            section = section,
                            profile = profile ?: Profile(),
                            scene = mapState?.scene,
                            thisYear = thisYear,
                            onSave = { saveProfile(it) { navController.popBackStack() } },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable<MainMenu> {
                        MainMenuScreen(
                            streak = streak,
                            doneToday = doneToday,
                            categories = repository.categories(),
                            poses = repository.poses(),
                            completedCategoryIds = completedIds,
                            onCategoryClick = { category ->
                                controller.startSession(category)
                                navController.navigate(Practice(category.id))
                            },
                            onCreditsClick = { navController.navigate(Credits) },
                            onMuscleMapClick = { navController.navigate(MuscleMapRoute) },
                            onSettingsClick = { navController.navigate(SettingsRoute) },
                        )
                    }

                    composable<MuscleMapRoute> {
                        val state = mapState
                        if (state == null) {
                            // Still building on first open: a spinner rather than a blank screen.
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                            return@composable
                        }
                        MuscleMapScreen(state = state, onBack = { navController.popBackStack() })
                    }

                    composable<Credits> {
                        CreditsScreen(text = credits, onBack = { navController.popBackStack() })
                    }

                    composable<Practice> { backStackEntry ->
                        val route: Practice = backStackEntry.toRoute()
                        val category = repository.categoryById(route.categoryId) ?: return@composable
                        val poses = repository.posesForCategory(category)
                        val state by controller.state.collectAsState()

                        PracticeScreen(
                            category = category,
                            poses = poses,
                            state = state,
                            onSkipIntro = { controller.skipIntro() },
                            onTogglePause = { controller.togglePause() },
                            onToggleVoice = { controller.toggleVoice() },
                            onBack = {
                                controller.cancel()
                                navController.popBackStack()
                            },
                            onNext = { controller.next() },
                            onPrevious = { controller.previous() },
                            onJumpTo = { controller.jumpTo(it) },
                        )
                    }

                    composable<Finish> { backStackEntry ->
                        val route: Finish = backStackEntry.toRoute()
                        val category = repository.categoryById(route.categoryId) ?: return@composable
                        val finishedPoses = repository.posesForCategory(category)
                        FinishScreen(
                            category = category,
                            streak = streak,
                            stretchCount = finishedPoses.size,
                            minutes = minutesFor(finishedPoses),
                            onRestart = {
                                controller.startSession(category)
                                navController.navigate(Practice(category.id)) {
                                    popUpTo(MainMenu) { inclusive = false }
                                }
                            },
                            onBackToMenu = {
                                controller.cancel()
                                navController.popBackStack(MainMenu, inclusive = false)
                            },
                        )
                    }
                }
            }
        }
    }
}

/** Where the app opens: setup until it was finished or skipped once, then the menu. */
fun startDestination(profile: Profile?): Any = if (profile == null) Onboarding else MainMenu

@Composable
private fun ProfileLoadError(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(Res.string.profile_load_failed), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text(stringResource(Res.string.try_again)) }
    }
}
