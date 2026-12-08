package dev.limber.navigation

import kotlinx.serialization.Serializable

@Serializable
object MainMenu

@Serializable
data class Practice(val categoryId: Int)

@Serializable
data class Finish(val categoryId: Int)

@Serializable
object Credits

@Serializable
object MuscleMapRoute

@Serializable
object Onboarding

@Serializable
object SettingsRoute

@Serializable
data class ProfileSectionRoute(val section: String)
