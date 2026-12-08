package dev.limber

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.limber.storage.profileRepository

fun main() {
    System.setProperty("apple.awt.application.appearance", "system")
    val profiles = profileRepository()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Limber",
        ) {
            App(profileRepository = profiles)
        }
    }
}
