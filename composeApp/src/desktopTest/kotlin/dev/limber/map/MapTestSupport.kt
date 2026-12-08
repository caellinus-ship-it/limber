package dev.limber.map

import dev.limber.core.map.MuscleArt
import dev.limber.core.map.Pt
import dev.limber.core.map.containsEvenOdd
import java.io.File

/** The real map scene, built from the committed art resource. */
val testScene: MapScene by lazy {
    MapScene.from(MuscleArt.parse(File("src/commonMain/composeResources/files/muscle_map.json").readText()))
}

/** A screen point, for this state's viewport, on an exposed part of the shape [artKey] that hits [areaId]. */
fun MuscleMapState.screenPointOn(artKey: String = "biceps_femoris_l", areaId: String = "hamstring_outer_l"): Pt {
    val shape = scene.shapes.first { it.artKey == artKey }
    val b = shape.bounds
    val p = (1 until 20).flatMap { i -> (1 until 20).map { j -> Pt(b.left + b.width * i / 20, b.top + b.height * j / 20) } }
        .first { containsEvenOdd(shape.polygons, it) && scene.hitTest(it)?.id == areaId }
    val vp = viewport!!
    return Pt(p.x * vp.scale + vp.offsetX, p.y * vp.scale + vp.offsetY)
}
