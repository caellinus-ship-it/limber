package dev.limber.core.map

/**
 * Where the map's scene sits on screen: screen = scene · [scale] + offset.
 * [fitScale] is the scale that fits the whole scene, so zoom limits and the
 * region/single-muscle switch can be stated relative to it.
 */
data class Viewport(val scale: Float, val offsetX: Float, val offsetY: Float, val fitScale: Float) {

    val relativeZoom: Float get() = scale / fitScale

    fun toScene(screen: Pt): Pt = Pt((screen.x - offsetX) / scale, (screen.y - offsetY) / scale)

    /** Zooms by [factor] keeping the scene point under [focus] in place; never past [MIN_ZOOM]..[MAX_ZOOM] of fit. */
    fun zoomAt(factor: Float, focus: Pt): Viewport {
        val target = (scale * factor).coerceIn(fitScale * MIN_ZOOM, fitScale * MAX_ZOOM)
        val applied = target / scale
        return copy(
            scale = target,
            offsetX = focus.x - (focus.x - offsetX) * applied,
            offsetY = focus.y - (focus.y - offsetY) * applied,
        )
    }

    fun pan(dx: Float, dy: Float): Viewport = copy(offsetX = offsetX + dx, offsetY = offsetY + dy)

    companion object {
        const val MIN_ZOOM = 0.6f
        const val MAX_ZOOM = 16f

        /** The whole [scene] centered in the view with [padding] on every side. */
        fun fit(scene: Bounds, viewWidth: Float, viewHeight: Float, padding: Float = 24f): Viewport {
            val scale = minOf((viewWidth - 2 * padding) / scene.width, (viewHeight - 2 * padding) / scene.height)
                .coerceAtLeast(0.0001f)
            return Viewport(
                scale = scale,
                offsetX = (viewWidth - scene.width * scale) / 2f - scene.left * scale,
                offsetY = (viewHeight - scene.height * scale) / 2f - scene.top * scale,
                fitScale = scale,
            )
        }
    }
}
