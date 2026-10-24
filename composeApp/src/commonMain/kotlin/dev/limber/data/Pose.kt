package dev.limber.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pose(
    val id: Int,
    val name: String,
    val description: String,
    @SerialName("base_time") val baseTime: Int,
    @SerialName("has_two_sides") val hasTwoSides: Boolean,
)
