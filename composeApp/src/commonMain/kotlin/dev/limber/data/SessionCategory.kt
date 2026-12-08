package dev.limber.data

/** A routine as the session player sees it: a name, a line about it, and its stretches in order. */
data class SessionCategory(
    val id: Int,
    val categoryName: String,
    val categoryDescription: String,
    val poses: List<Int>,
)
