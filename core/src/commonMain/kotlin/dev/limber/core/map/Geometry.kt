package dev.limber.core.map

import kotlin.math.PI
import kotlin.math.atan2

data class Pt(val x: Float, val y: Float)

data class Bounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f

    fun contains(p: Pt): Boolean = p.x in left..right && p.y in top..bottom
}

/** One drawing command of a path, in absolute coordinates. */
sealed interface Seg {
    data class Move(val p: Pt) : Seg
    data class Line(val p: Pt) : Seg
    data class Cubic(val c1: Pt, val c2: Pt, val p: Pt) : Seg
    data object Close : Seg
}

/**
 * Parser for the subset of SVG path data the muscle art uses: absolute M, L, H,
 * V, C and Z. Anything else is rejected loudly rather than drawn wrong.
 */
object SvgPath {
    private val token = Regex("([A-DF-Za-df-z])|([-+]?(?:\\d+\\.?\\d*|\\.\\d+)(?:[eE][-+]?\\d+)?)")

    fun parse(d: String): List<Seg> {
        val out = mutableListOf<Seg>()
        var command: Char? = null
        val nums = mutableListOf<Float>()
        var current = Pt(0f, 0f)

        fun flush() {
            val c = command ?: return
            when (c) {
                'M', 'L' -> {
                    require(nums.size % 2 == 0) { "odd number of coordinates for '$c'" }
                    nums.chunked(2).forEachIndexed { i, (x, y) ->
                        current = Pt(x, y)
                        // Extra pairs after a moveto are implicit linetos.
                        out += if (c == 'M' && i == 0) Seg.Move(current) else Seg.Line(current)
                    }
                }
                'H' -> nums.forEach { x ->
                    current = Pt(x, current.y)
                    out += Seg.Line(current)
                }
                'V' -> nums.forEach { y ->
                    current = Pt(current.x, y)
                    out += Seg.Line(current)
                }
                'C' -> {
                    require(nums.size % 6 == 0) { "'C' needs coordinates in sixes" }
                    nums.chunked(6).forEach { n ->
                        current = Pt(n[4], n[5])
                        out += Seg.Cubic(Pt(n[0], n[1]), Pt(n[2], n[3]), current)
                    }
                }
                'Z' -> out += Seg.Close
            }
            nums.clear()
        }

        for (match in token.findAll(d)) {
            val letter = match.groups[1]?.value
            if (letter != null) {
                flush()
                val c = letter[0]
                require(c in "MLHVCZ") { "Unsupported path command '$c' (only absolute M L H V C Z)" }
                command = c
                if (c == 'Z') {
                    flush()
                    command = null
                }
            } else {
                nums += match.value.toFloat()
            }
        }
        flush()
        return out
    }
}

/** Polygons approximating the path, one per subpath; cubics become [stepsPerCurve] straight pieces. */
fun flatten(segs: List<Seg>, stepsPerCurve: Int = 8): List<List<Pt>> {
    val polygons = mutableListOf<List<Pt>>()
    var current = mutableListOf<Pt>()
    var last = Pt(0f, 0f)
    for (seg in segs) {
        when (seg) {
            is Seg.Move -> {
                if (current.size > 1) polygons += current
                current = mutableListOf(seg.p)
                last = seg.p
            }
            is Seg.Line -> {
                current += seg.p
                last = seg.p
            }
            is Seg.Cubic -> {
                val p0 = last
                for (i in 1..stepsPerCurve) {
                    current += cubicAt(p0, seg.c1, seg.c2, seg.p, i.toFloat() / stepsPerCurve)
                }
                last = seg.p
            }
            Seg.Close -> Unit
        }
    }
    if (current.size > 1) polygons += current
    return polygons
}

private fun cubicAt(p0: Pt, p1: Pt, p2: Pt, p3: Pt, t: Float): Pt {
    val u = 1 - t
    val a = u * u * u
    val b = 3 * u * u * t
    val c = 3 * u * t * t
    val e = t * t * t
    return Pt(a * p0.x + b * p1.x + c * p2.x + e * p3.x, a * p0.y + b * p1.y + c * p2.y + e * p3.y)
}

fun boundsOf(polygons: List<List<Pt>>): Bounds {
    val all = polygons.flatten()
    require(all.isNotEmpty()) { "no points" }
    return Bounds(all.minOf { it.x }, all.minOf { it.y }, all.maxOf { it.x }, all.maxOf { it.y })
}

/** Even-odd point-in-polygon over every subpath (ray casting), so holes are excluded. */
fun containsEvenOdd(polygons: List<List<Pt>>, p: Pt): Boolean {
    var inside = false
    for (poly in polygons) {
        var j = poly.size - 1
        for (i in poly.indices) {
            val a = poly[i]
            val b = poly[j]
            if ((a.y > p.y) != (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) inside = !inside
            j = i
        }
    }
    return inside
}

/** The long axis of a shape's outline (principal component), in degrees within (-90, 90]; 0 = horizontal. */
fun principalAngleDegrees(points: List<Pt>): Float {
    val n = points.size.toFloat()
    val mx = points.sumOf { it.x.toDouble() } / n
    val my = points.sumOf { it.y.toDouble() } / n
    var sxx = 0.0
    var syy = 0.0
    var sxy = 0.0
    for (p in points) {
        val dx = p.x - mx
        val dy = p.y - my
        sxx += dx * dx
        syy += dy * dy
        sxy += dx * dy
    }
    val degrees = (0.5 * atan2(2 * sxy, sxx - syy) * 180.0 / PI).toFloat()
    return if (degrees <= -90f) degrees + 180f else degrees
}
