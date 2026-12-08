package dev.limber

import androidx.compose.ui.window.ComposeUIViewController
import dev.limber.storage.profileRepository

private val profiles by lazy { profileRepository() }

fun MainViewController() = ComposeUIViewController { App(profileRepository = profiles) }
