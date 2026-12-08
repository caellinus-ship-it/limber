package dev.limber.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.limber.data.Pose
import dev.limber.ui.theme.Motion
import dev.limber.ui.theme.Radius
import dev.limber.ui.theme.Shapes
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.go_to_stretch
import org.jetbrains.compose.resources.stringResource

/**
 * The routine at a glance: done stretches dimmed with a tick, the current one larger and ringed
 * in red, the rest waiting. Follows the current stretch as the session moves on. With [onSelect],
 * tapping a stretch goes straight to it.
 */
@Composable
fun PosePreviewStrip(
    poses: List<Pose>,
    currentIndex: Int,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    onSelect: ((Int) -> Unit)? = null,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(currentIndex) {
        if (currentIndex in poses.indices) {
            listState.animateScrollToItem(currentIndex)
        }
    }
    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth().height(ACTIVE_SIZE),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = contentPadding,
    ) {
        itemsIndexed(poses, key = { _, pose -> pose.id }) { index, pose ->
            val label = stringResource(Res.string.go_to_stretch, pose.name)
            val select = if (onSelect != null && index != currentIndex) {
                Modifier.clip(Shapes.small).clickable(onClickLabel = label) { onSelect(index) }
            } else {
                Modifier
            }
            StripItem(pose = pose, done = index < currentIndex, active = index == currentIndex, modifier = select)
        }
    }
}

@Composable
private fun StripItem(pose: Pose, done: Boolean, active: Boolean, modifier: Modifier = Modifier) {
    val size by animateDpAsState(
        if (active) ACTIVE_SIZE else IDLE_SIZE,
        spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "stripSize",
    )
    val fade by animateFloatAsState(
        when {
            active -> 1f
            done -> 0.45f
            else -> 0.8f
        },
        tween(Motion.MEDIUM),
        label = "stripFade",
    )
    val ring = if (active) MaterialTheme.colorScheme.primary else Color.Transparent
    Box(
        modifier = modifier
            .size(size)
            .border(BorderStroke(2.dp, ring), Shapes.small),
    ) {
        PoseImage(pose = pose, modifier = Modifier.fillMaxSize().padding(if (active) 3.dp else 0.dp).alpha(fade), shape = if (active) RoundedCornerShape(Radius.small - 3.dp) else Shapes.small)
        if (done) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
            }
        }
    }
}

private val ACTIVE_SIZE = 64.dp
private val IDLE_SIZE = 52.dp
