package dev.limber.core.map

import dev.limber.core.body.BodyView
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** What a shape in the muscle art is, which decides how it is drawn and whether a tap can hit it. */
enum class ShapeKind { DEEP, SKIN, TENDON, MUSCLE, LINE }

/** One SVG path. [artKey] is set only for MUSCLE shapes and maps to a BodyArea. */
@Serializable
data class ArtShape(val kind: ShapeKind, val d: String, val artKey: String? = null)

@Serializable
data class Ellipse(val cx: Float, val cy: Float, val rx: Float, val ry: Float)

/** A tappable area the art has no shape for (lower back, hip flexor, lower calf, bottom of the foot). */
@Serializable
data class ArtOverlay(val areaId: String, val ellipse: Ellipse)

/** One view of the body, in its own art coordinates; [shapes] are in paint order. */
@Serializable
data class ArtView(
    val id: BodyView,
    val width: Float,
    val height: Float,
    val shapes: List<ArtShape>,
    val overlays: List<ArtOverlay>,
)

/**
 * The muscle map art, generated from the CC BY 4.0 SVGs in `art/body-atlas` by
 * `scripts/muscle-art/build_muscle_map.py` into `files/muscle_map.json`.
 */
@Serializable
data class MuscleArt(val views: List<ArtView>) {
    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): MuscleArt = json.decodeFromString(serializer(), text)
    }
}
