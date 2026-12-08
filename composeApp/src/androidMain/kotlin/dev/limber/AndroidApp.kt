package dev.limber

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import dev.limber.storage.profileRepository
import dev.limber.ui.theme.DarkColorScheme

/**
 * Limber is dark-only for now, and does not use Material You wallpaper colors:
 * the palette is part of the design (spec §7), so the system must not replace it.
 */
@Composable
fun AndroidApp(activity: ComponentActivity) {
    LaunchedEffect(Unit) {
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
    }

    val profileRepository = remember { profileRepository(activity) }
    App(profileRepository = profileRepository, colorScheme = DarkColorScheme)
}
