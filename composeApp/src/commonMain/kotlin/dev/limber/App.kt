@file:OptIn(ExperimentalComposeUiApi::class)

package dev.limber

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.limber.audio.rememberAudioPlayer
import dev.limber.breathing.BreathingController
import dev.limber.data.BreathingRepository
import dev.limber.data.Difficulty
import dev.limber.data.YogaRepository
import dev.limber.navigation.AppNavHost
import dev.limber.navigation.BreathingMenu
import dev.limber.navigation.BreathingSession
import dev.limber.navigation.Finish
import dev.limber.navigation.MainMenu
import dev.limber.navigation.Practice
import dev.limber.session.SessionController
import dev.limber.storage.UserStorage
import dev.limber.ui.screens.BreathingMenuScreen
import dev.limber.ui.screens.BreathingSessionScreen
import dev.limber.ui.screens.FinishScreen
import dev.limber.ui.screens.MainMenuScreen
import dev.limber.ui.screens.PracticeScreen
import dev.limber.ui.theme.DarkColorScheme
import dev.limber.ui.theme.LightColorScheme
import dev.limber.ui.theme.LimberTheme

@Composable
fun App(colorScheme: ColorScheme? = null) {
    val resolvedScheme = colorScheme
        ?: if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme

    val repository = remember { YogaRepository() }
    val breathingRepository = remember { BreathingRepository() }
    val storage = remember { UserStorage() }
    val audioPlayer = rememberAudioPlayer()
    val navController = rememberNavController()
    val controller = remember(navController) {
        SessionController(repository, storage, audioPlayer, navController)
    }
    val breathingController = remember { BreathingController() }

    DisposableEffect(controller, breathingController) {
        onDispose {
            controller.dispose()
            breathingController.dispose()
        }
    }

    var loaded by rememberSaveable { mutableStateOf(false) }
    var streak by remember { mutableStateOf(0) }
    var totalXp by remember { mutableStateOf(0) }
    var completedIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var selectedDifficulty by rememberSaveable { mutableStateOf(Difficulty.INTERMEDIATE) }
    var lastXpGained by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        repository.loadAll()
        breathingRepository.loadAll()
        streak = storage.refreshStreakOnLaunch()
        totalXp = storage.getTotalXp()
        completedIds = storage.completedCategoryIds()
        loaded = true
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, controller, breathingController) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    val state = controller.state.value
                    if (state != null && !state.paused) controller.togglePause()
                    val breathingState = breathingController.state.value
                    if (breathingState != null && !breathingState.paused) {
                        breathingController.togglePause()
                    }
                }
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
                if (!loaded) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    return@Box
                }

                AppNavHost(
                    navController = navController,
                    startDestination = MainMenu,
                ) {
                    composable<MainMenu> {
                        MainMenuScreen(
                            streak = streak,
                            totalXp = totalXp,
                            categories = repository.categories(),
                            poses = repository.poses(),
                            completedCategoryIds = completedIds,
                            onCategoryClick = { category ->
                                controller.startSession(category, selectedDifficulty)
                                navController.navigate(Practice(category.id))
                            },
                            onBreathingClick = {
                                navController.navigate(BreathingMenu)
                            },
                        )
                    }

                    composable<BreathingMenu> {
                        BreathingMenuScreen(
                            techniques = breathingRepository.techniques(),
                            onTechniqueClick = { technique ->
                                breathingController.start(technique)
                                navController.navigate(BreathingSession(technique.id))
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable<BreathingSession> { backStackEntry ->
                        val route: BreathingSession = backStackEntry.toRoute()
                        val technique = breathingRepository.techniqueById(route.techniqueId)
                            ?: return@composable
                        val breathingState by breathingController.state.collectAsState()

                        BreathingSessionScreen(
                            technique = technique,
                            state = breathingState,
                            onTogglePause = { breathingController.togglePause() },
                            onBack = {
                                breathingController.cancel()
                                navController.popBackStack()
                            },
                        )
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
                            selectedDifficulty = selectedDifficulty,
                            onDifficultyChange = {
                                selectedDifficulty = it
                                controller.setDifficulty(it)
                            },
                            onSkipIntro = { controller.skipIntro() },
                            onTogglePause = { controller.togglePause() },
                            onToggleVoice = { controller.toggleVoice() },
                            onBack = {
                                controller.cancel()
                                navController.popBackStack()
                            },
                            onFinished = {
                                // SessionController handles navigation; refresh local state here.
                                val newTotalXp = storage.getTotalXp()
                                lastXpGained = (newTotalXp - totalXp).coerceAtLeast(0)
                                streak = storage.getStreak()
                                totalXp = newTotalXp
                                completedIds = storage.completedCategoryIds()
                            },
                        )
                    }

                    composable<Finish> { backStackEntry ->
                        val route: Finish = backStackEntry.toRoute()
                        val category = repository.categoryById(route.categoryId) ?: return@composable
                        FinishScreen(
                            category = category,
                            streak = streak,
                            xpGained = lastXpGained,
                            totalXpAfter = totalXp,
                            onRestart = {
                                controller.startSession(category, selectedDifficulty)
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
