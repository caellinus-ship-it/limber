package dev.limber.core.theme

import dev.limber.core.body.Mark

/**
 * Limber's four colors (spec §7). Square scheme: the marks sit 90°, 180° and
 * 270° round the color wheel from the sinew-red highlight, at its saturation
 * and lightness, so the set reads as one family. ARGB, so both Compose and
 * tests can use them without a UI dependency.
 */
object Palette {
    const val BODY: Long = 0xFFA12C2C
    const val BODY_HIGHLIGHT: Long = 0xFFC54D4D
    const val TIGHT: Long = 0xFF8AC64E
    const val SORE: Long = 0xFF4EC6C6
    const val PAIN: Long = 0xFF8A4EC6

    fun forMark(mark: Mark): Long = when (mark) {
        Mark.TIGHT -> TIGHT
        Mark.SORE -> SORE
        Mark.PAIN -> PAIN
    }
}
