@file:OptIn(ExperimentalComposeUiApi::class, ExperimentalResourceApi::class)

package dev.limber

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
import dev.limber.core.map.MuscleArt
import dev.limber.data.StretchRepository
import dev.limber.map.MapScene
import dev.limber.map.MuscleMapState
import dev.limber.navigation.AppNavHost
import dev.limber.navigation.Credits
import dev.limber.navigation.Finish
import dev.limber.navigation.MainMenu
import dev.limber.navigation.MuscleMapRoute
import dev.limber.navigation.Practice
import dev.limber.session.SessionController
import dev.limber.storage.UserStorage
import dev.limber.ui.screens.CreditsScreen
import dev.limber.ui.screens.FinishScreen
import dev.limber.ui.screens.MainMenuScreen
import dev.limber.ui.screens.MuscleMapScreen
import dev.limber.ui.screens.PracticeScreen
import dev.limber.ui.theme.DarkColorScheme
import dev.limber.ui.theme.LimberTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import limber.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

@Composable
fun App(colorScheme: ColorScheme? = null) {
    val resolvedScheme = colorScheme
        ?: DarkColorScheme

    val repository = remember { StretchRepository() }
    val storage = remember { UserStorage() }
    val audioPlayer = rememberAudioPlayer()
    val navController = rememberNavController()
    val controller = remember(navController) {
        SessionController(repository, storage, audioPlayer, navController)
    }
    DisposableEffect(controller) {
        onDispose { controller.dispose() }
    }

    var loaded by rememberSaveable { mutableStateOf(false) }
    var streak by remember { mutableStateOf(0) }
    var completedIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var credits by remember { mutableStateOf("") }
    // Held here, not in the route, so marks survive leaving the map and coming back.
    var mapState by remember { mutableStateOf<MuscleMapState?>(null) }

    LaunchedEffect(Unit) {
        streak = storage.refreshStreakOnLaunch()
        completedIds = storage.completedCategoryIds()
        credits = Res.readBytes("files/credits.md").decodeToString()
        loaded = true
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
                    if (state != null && !state.paused) controller.togglePause()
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
                            categories = repository.categories(),
                            poses = repository.poses(),
                            completedCategoryIds = completedIds,
                            onCategoryClick = { category ->
                                controller.startSession(category)
                                navController.navigate(Practice(category.id))
                            },
                            onCreditsClick = { navController.navigate(Credits) },
                            onMuscleMapClick = { navController.navigate(MuscleMapRoute) },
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
                            onFinished = {
                                // SessionController handles navigation; refresh local state here.
                                streak = storage.getStreak()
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
