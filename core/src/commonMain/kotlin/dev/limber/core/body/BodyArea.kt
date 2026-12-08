package dev.limber.core.body

enum class Side { LEFT, RIGHT, CENTER }

/** The two views of the body the muscle map shows. */
enum class BodyView { FRONT, BACK }

/** What a person marks on the map each morning. */
enum class Mark { TIGHT, SORE, PAIN }

/** The plain-English area a muscle belongs to: what a tap marks when zoomed out. */
enum class Region(val displayName: String) {
    NECK("Neck"),
    SHOULDERS("Shoulders"),
    CHEST("Chest"),
    BICEPS("Biceps"),
    BACK_OF_ARM("Back of arm"),
    FOREARM("Forearm"),
    UPPER_BACK("Upper back"),
    BACK("Back"),
    LOWER_BACK("Lower back"),
    CORE("Core"),
    HIP_FLEXORS("Hip flexors"),
    GLUTES_HIPS("Glutes & hips"),
    INNER_THIGH("Inner thigh / groin"),
    OUTER_THIGH("Outer thigh (IT band)"),
    QUADS("Quads (front of thigh)"),
    HAMSTRINGS("Hamstrings"),
    SHINS("Shins"),
    CALVES("Calves"),
    FEET("Feet"),
}

/**
 * One tappable area of the muscle map. [id] is stable across releases: marks,
 * injuries and routines refer to areas by it. Left and right are the body's
 * own sides, matching the art's `_l`/`_r` suffixes.
 */
data class BodyArea(
    val id: String,
    val region: Region,
    val name: String,
    val side: Side,
    /**
     * The muscle-art element ids this area covers. Several shapes can share one
     * area (the art splits some muscles into segments). Empty for areas the art
     * lacks, which are drawn as overlays.
     */
    val artKeys: Set<String>,
) {
    val label: String
        get() = withSide(name, side)
}

/**
 * [name] with the body side added: "Calf (left)". A name that already ends in
 * brackets takes the side inside them, "Biceps (inner, left)", not a second pair.
 */
fun withSide(name: String, side: Side): String {
    val word = when (side) {
        Side.LEFT -> "left"
        Side.RIGHT -> "right"
        Side.CENTER -> return name
    }
    return if (name.endsWith(")")) "${name.dropLast(1)}, $word)" else "$name ($word)"
}
