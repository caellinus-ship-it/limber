package dev.limber.map

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.limber.core.body.BodyView
import dev.limber.core.body.Granularity
import dev.limber.core.map.Pt
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.map_back
import limber.composeapp.generated.resources.map_fit
import limber.composeapp.generated.resources.map_front
import limber.composeapp.generated.resources.map_mode_area
import limber.composeapp.generated.resources.map_mode_region
import limber.composeapp.generated.resources.map_zoom_in
import limber.composeapp.generated.resources.map_zoom_out
import org.jetbrains.compose.resources.stringResource
import kotlin.math.exp

private const val BUTTON_ZOOM = 1.6f

/** Wheel or trackpad scroll → zoom factor; one notch of a mouse wheel is roughly ×1.16. */
private const val SCROLL_ZOOM_RATE = 0.15f

/**
 * The interactive muscle map: drag to pan, pinch or scroll to zoom at the
 * pointer, tap to mark. Buttons for zoom, fit, and
 * jumping to the front or back; a label says what a tap marks right now.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MuscleMap(state: MuscleMapState, modifier: Modifier = Modifier) {
    val density = LocalDensity.current.density
    Box(modifier.clipToBounds()) {
        MuscleMapCanvas(
            scene = state.scene,
            marks = state.marks,
            viewport = state.viewport,
            modifier = Modifier
                .fillMaxSize()
                .testTag(MUSCLE_MAP_TAG)
                .onSizeChanged { state.onResize(it.width.toFloat(), it.height.toFloat(), density) }
                .pointerInput(state) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        state.onPan(pan.x, pan.y)
                        if (zoom != 1f) state.onZoom(zoom, centroid.toPt())
                    }
                }
                .pointerInput(state) {
                    // No double-tap zoom: it would hold every tap for the double-tap timeout
                    // and turn quick tight→sore→pain taps into a zoom. Pinch, scroll and + zoom.
                    detectTapGestures(onTap = { state.onTap(it.toPt()) })
                }
                .pointerInput(state) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type != PointerEventType.Scroll) continue
                            val change = event.changes.firstOrNull() ?: continue
                            val dy = change.scrollDelta.y
                            if (dy != 0f) {
                                state.onZoom(exp(-dy * SCROLL_ZOOM_RATE), change.position.toPt())
                                change.consume()
                            }
                        }
                    }
                },
        )

        Row(
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilledTonalButton(onClick = { state.show(BodyView.FRONT) }) { Text(stringResource(Res.string.map_front)) }
            FilledTonalButton(onClick = { state.show(BodyView.BACK) }) { Text(stringResource(Res.string.map_back)) }
        }

        Column(
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MapButton(Icons.Filled.Add, stringResource(Res.string.map_zoom_in)) { state.onZoom(BUTTON_ZOOM, state.center()) }
            MapButton(Icons.Filled.Remove, stringResource(Res.string.map_zoom_out)) { state.onZoom(1 / BUTTON_ZOOM, state.center()) }
            MapButton(Icons.Filled.CenterFocusStrong, stringResource(Res.string.map_fit)) { state.fit() }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
        ) {
            Text(
                text = stringResource(
                    if (state.granularity == Granularity.AREA) Res.string.map_mode_area else Res.string.map_mode_region,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun MapButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    FilledTonalIconButton(onClick = onClick, modifier = Modifier.size(40.dp)) {
        Icon(imageVector = icon, contentDescription = label)
    }
}

private fun Offset.toPt() = Pt(x, y)
