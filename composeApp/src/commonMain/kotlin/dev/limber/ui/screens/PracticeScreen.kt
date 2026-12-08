package dev.limber.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.limber.data.Pose
import dev.limber.data.SessionCategory
import dev.limber.session.HoldingCue
import dev.limber.session.SessionController
import dev.limber.session.SessionPhase
import dev.limber.session.SessionUiState
import dev.limber.session.holdingCue
import dev.limber.ui.components.BackIcon
import dev.limber.ui.components.PoseImage
import dev.limber.ui.components.PosePreviewStrip
import dev.limber.ui.components.RollingTimer
import dev.limber.ui.components.SessionProgressBar
import dev.limber.ui.theme.Motion
import dev.limber.ui.theme.Shapes
import dev.limber.ui.theme.Spacing
import dev.limber.ui.theme.TimerStyle
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.back
import limber.composeapp.generated.resources.cancel
import limber.composeapp.generated.resources.first_up
import limber.composeapp.generated.resources.get_ready
import limber.composeapp.generated.resources.next_stretch
import limber.composeapp.generated.resources.pause
import limber.composeapp.generated.resources.previous_stretch
import limber.composeapp.generated.resources.quit
import limber.composeapp.generated.resources.quit_session_message
import limber.composeapp.generated.resources.quit_session_title
import limber.composeapp.generated.resources.resume
import limber.composeapp.generated.resources.skip_intro
import limber.composeapp.generated.resources.timer_almost_done
import limber.composeapp.generated.resources.timer_get_ready
import limber.composeapp.generated.resources.timer_hold
import limber.composeapp.generated.resources.timer_keep_moving
import limber.composeapp.generated.resources.timer_next_soon
import limber.composeapp.generated.resources.timer_other_side
import limber.composeapp.generated.resources.total_duration
import limber.composeapp.generated.resources.voice_off
import limber.composeapp.generated.resources.voice_on
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    category: SessionCategory,
    poses: List<Pose>,
    state: SessionUiState?,
    onSkipIntro: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleVoice: () -> Unit,
    onBack: () -> Unit,
    onFinished: () -> Unit = {},
    onNext: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onJumpTo: (Int) -> Unit = {},
) {
    val phase = state?.phase ?: SessionPhase.Idle
    val voiceEnabled = state?.voiceEnabled ?: true

    LaunchedEffect(phase) {
        if (phase is SessionPhase.Finished) onFinished()
    }

    var showQuitDialog by rememberSaveable { mutableStateOf(false) }

    // Keyboard on desktop: space pauses, the arrows move between stretches, Escape asks to stop.
    // onKeyEvent, not the preview: a focused button gets Space first, so keyboard users can press it.
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focus)
            .focusable()
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown || showQuitDialog) return@onKeyEvent false
                when (event.key) {
                    Key.Spacebar -> {
                        if (phase is SessionPhase.Intro) {
                            onSkipIntro()
                        } else if (phase is SessionPhase.Holding) {
                            onTogglePause()
                        }
                        true
                    }
                    Key.DirectionRight -> {
                        if (phase is SessionPhase.Intro) onSkipIntro() else onNext()
                        true
                    }
                    Key.DirectionLeft -> {
                        if (phase is SessionPhase.Holding) onPrevious()
                        phase is SessionPhase.Holding
                    }
                    Key.Escape -> {
                        if (phase is SessionPhase.Intro) onBack() else showQuitDialog = true
                        true
                    }
                    else -> false
                }
            },
    ) {
        TopAppBar(
            title = {
                Text(
                    text = category.categoryName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            navigationIcon = {
                IconButton(onClick = {
                    if (phase is SessionPhase.Intro) onBack() else showQuitDialog = true
                }) {
                    Icon(
                        imageVector = BackIcon,
                        contentDescription = stringResource(Res.string.back),
                    )
                }
            },
            actions = {
                // The label lives on the button, so the crossfade never reads out both states at once.
                val voiceLabel = stringResource(if (voiceEnabled) Res.string.voice_on else Res.string.voice_off)
                IconButton(
                    onClick = onToggleVoice,
                    modifier = Modifier.semantics { contentDescription = voiceLabel },
                ) {
                    Crossfade(voiceEnabled, animationSpec = tween(Motion.SHORT), label = "voice") { on ->
                        Icon(
                            imageVector = if (on) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = null,
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        // Keyed on the kind of phase, not its seconds, so a tick doesn't restart the transition.
        AnimatedContent(
            targetState = phase,
            contentKey = { it::class },
            transitionSpec = {
                (fadeIn(tween(Motion.LONG)) + scaleIn(tween(Motion.LONG, easing = Motion.EmphasizedDecelerate), initialScale = 0.96f))
                    .togetherWith(fadeOut(tween(Motion.SHORT)))
            },
            modifier = Modifier.fillMaxSize(),
            label = "phase",
        ) { current ->
            when (current) {
                SessionPhase.Idle -> Box(modifier = Modifier.fillMaxSize())

                is SessionPhase.Intro -> IntroBody(
                    poses = poses,
                    secondsRemaining = current.secondsRemaining,
                    onSkip = onSkipIntro,
                )

                is SessionPhase.Holding -> {
                    if (state != null) {
                        HoldingBody(
                            poses = poses,
                            state = state,
                            phase = current,
                            controls = PlayerControls(onTogglePause, onNext, onPrevious, onJumpTo),
                        )
                    }
                }

                // Navigation takes over from here; keep the screen calm rather than flashing a placeholder.
                SessionPhase.Finished -> Box(modifier = Modifier.fillMaxSize())
            }
        }
    }

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            title = { Text(stringResource(Res.string.quit_session_title)) },
            text = { Text(stringResource(Res.string.quit_session_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showQuitDialog = false
                    onBack()
                }) {
                    Text(stringResource(Res.string.quit), color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) {
                    Text(stringResource(Res.string.cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            shape = Shapes.large,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
    }
}

@Composable
private fun IntroBody(
    poses: List<Pose>,
    secondsRemaining: Int,
    onSkip: () -> Unit,
) {
    val totalSeconds = poses.sumOf { it.baseTime.coerceAtLeast(1) }
    val first = poses.firstOrNull()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            Row(
                modifier = Modifier.fillMaxSize().padding(Spacing.l),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (first != null) {
                    PoseImage(pose = first, modifier = Modifier.fillMaxHeight().aspectRatio(1f), shape = Shapes.large)
                }
                Spacer(Modifier.width(Spacing.xl))
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    IntroInfo(
                        first = first,
                        secondsRemaining = secondsRemaining,
                        minutes = minutes,
                        seconds = seconds,
                        onSkip = onSkip,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.l, vertical = Spacing.s),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (first != null) {
                    PoseImage(
                        pose = first,
                        modifier = Modifier.weight(1f, fill = false).aspectRatio(1f),
                        shape = Shapes.large,
                    )
                }
                Spacer(Modifier.height(Spacing.xl))
                IntroInfo(
                    first = first,
                    secondsRemaining = secondsRemaining,
                    minutes = minutes,
                    seconds = seconds,
                    onSkip = onSkip,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.IntroInfo(
    first: Pose?,
    secondsRemaining: Int,
    minutes: Int,
    seconds: Int,
    onSkip: () -> Unit,
) {
    Text(
        text = stringResource(Res.string.get_ready),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
    )
    if (first != null) {
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = stringResource(Res.string.first_up, first.name),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
    Spacer(Modifier.height(Spacing.l))
    CountdownRing(fraction = secondsRemaining / SessionController.INTRO_SECONDS.toFloat()) {
        RollingTimer(totalSeconds = secondsRemaining, style = TimerStyle.copy(fontSize = 44.sp, lineHeight = 48.sp))
        Text(
            text = stringResource(Res.string.timer_get_ready),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Spacer(Modifier.height(Spacing.l))
    InfoPill(Icons.Outlined.Schedule, stringResource(Res.string.total_duration, minutes, seconds))
    Spacer(Modifier.height(Spacing.l))
    OutlinedButton(
        onClick = onSkip,
        modifier = Modifier.heightIn(min = 48.dp),
        shape = Shapes.pill,
        contentPadding = PaddingValues(horizontal = Spacing.xl, vertical = Spacing.m),
    ) {
        Text(stringResource(Res.string.skip_intro))
        Spacer(Modifier.width(Spacing.s))
        Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

/** A ring that empties as the countdown runs, gliding between seconds. */
@Composable
private fun CountdownRing(fraction: Float, content: @Composable ColumnScope.() -> Unit) {
    val shown by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(RING_GLIDE_MILLIS), label = "ring")
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val fill = MaterialTheme.colorScheme.primary
    Box(modifier = Modifier.size(RING_SIZE), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            drawCircle(track, radius = size.minDimension / 2f - stroke / 2f, style = Stroke(stroke))
            drawArc(
                color = fill,
                startAngle = -90f,
                sweepAngle = 360f * shown,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, content = content)
    }
}

@Composable
private fun InfoPill(icon: ImageVector, text: String, highlighted: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .clip(Shapes.pill)
            .background(if (highlighted) colors.primaryContainer else colors.surfaceContainerHigh)
            .padding(horizontal = Spacing.m + 2.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (highlighted) colors.onPrimaryContainer else colors.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (highlighted) colors.onPrimaryContainer else colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun HoldingBody(
    poses: List<Pose>,
    state: SessionUiState,
    phase: SessionPhase.Holding,
    controls: PlayerControls,
) {
    val pose = poses.getOrNull(phase.poseIndex) ?: return
    val cue = holdingCue(phase, pose.moving)
    val label = when (cue) {
        HoldingCue.NEXT_SOON -> stringResource(Res.string.timer_next_soon)
        HoldingCue.ALMOST_DONE -> stringResource(Res.string.timer_almost_done)
        HoldingCue.OTHER_SIDE -> stringResource(Res.string.timer_other_side)
        HoldingCue.KEEP_MOVING -> stringResource(Res.string.timer_keep_moving)
        HoldingCue.HOLD -> stringResource(Res.string.timer_hold)
    }
    // Paused: the figure steps back a little, so the state reads at a glance.
    val figureAlpha by animateFloatAsState(if (state.paused) 0.45f else 1f, tween(Motion.MEDIUM), label = "pausedDim")
    Column(modifier = Modifier.fillMaxSize()) {
        SessionProgressBar(
            progress = state.progress,
            modifier = Modifier.padding(horizontal = Spacing.l, vertical = Spacing.xs).fillMaxWidth().height(8.dp),
        )
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val figure: @Composable (Modifier) -> Unit = { mod ->
                // A new stretch or the other side crossfades in instead of snapping.
                val target = phase.poseIndex to phase.sideSwitched
                Crossfade(
                    targetState = target,
                    animationSpec = tween(Motion.LONG),
                    modifier = mod.graphicsLayer { alpha = figureAlpha },
                    label = "figure",
                ) { shownState ->
                    val (index, mirrored) = shownState
                    val shown = poses.getOrNull(index) ?: pose
                    // Only the incoming figure is read out; the outgoing one is just fading away.
                    val outgoing = if (shownState != target) Modifier.clearAndSetSemantics {} else Modifier
                    PoseImage(
                        pose = shown,
                        modifier = Modifier.fillMaxSize().then(outgoing),
                        animate = true,
                        mirrored = mirrored,
                        shape = Shapes.large,
                    )
                }
            }
            if (maxWidth > maxHeight) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(Spacing.l),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    figure(Modifier.fillMaxHeight().aspectRatio(1f))
                    Spacer(Modifier.width(Spacing.xl))
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        HoldingInfo(
                            pose = pose,
                            secondsRemaining = phase.secondsRemaining,
                            label = label,
                            cue = cue,
                            poses = poses,
                            currentIndex = phase.poseIndex,
                            paused = state.paused,
                            controls = controls,
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(vertical = Spacing.s),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    figure(Modifier.padding(horizontal = Spacing.l).weight(1f, fill = false).aspectRatio(1f))
                    Spacer(Modifier.height(Spacing.l))
                    HoldingInfo(
                        pose = pose,
                        secondsRemaining = phase.secondsRemaining,
                        label = label,
                        cue = cue,
                        poses = poses,
                        currentIndex = phase.poseIndex,
                        paused = state.paused,
                        controls = controls,
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldingInfo(
    pose: Pose,
    secondsRemaining: Int,
    label: String,
    cue: HoldingCue,
    poses: List<Pose>,
    currentIndex: Int,
    paused: Boolean,
    controls: PlayerControls,
) {
    AnimatedContent(
        targetState = pose.name,
        transitionSpec = { fadeIn(tween(Motion.MEDIUM)) togetherWith fadeOut(tween(Motion.SHORT)) },
        label = "poseName",
    ) { name ->
        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = Spacing.l),
        )
    }
    // How to do it, right under the name: the figure shows the shape, this says where to feel it.
    AnimatedContent(
        targetState = pose.description,
        transitionSpec = { fadeIn(tween(Motion.MEDIUM)) togetherWith fadeOut(tween(Motion.SHORT)) },
        label = "poseCue",
    ) { text ->
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 520.dp).padding(horizontal = Spacing.xl, vertical = Spacing.xs),
        )
    }
    RollingTimer(totalSeconds = secondsRemaining)
    AnimatedContent(
        targetState = cue to label,
        transitionSpec = { fadeIn(tween(Motion.MEDIUM)) togetherWith fadeOut(tween(Motion.SHORT)) },
        label = "cue",
    ) { (shownCue, text) ->
        InfoPill(
            icon = when (shownCue) {
                HoldingCue.HOLD -> Icons.Outlined.Timer
                HoldingCue.KEEP_MOVING -> Icons.Filled.Autorenew
                HoldingCue.OTHER_SIDE -> Icons.Filled.SwapHoriz
                HoldingCue.NEXT_SOON -> Icons.Filled.SkipNext
                HoldingCue.ALMOST_DONE -> Icons.Filled.Flag
            },
            text = text,
            highlighted = shownCue != HoldingCue.HOLD && shownCue != HoldingCue.KEEP_MOVING,
        )
    }
    Spacer(Modifier.height(Spacing.l))
    PosePreviewStrip(poses = poses, currentIndex = currentIndex, onSelect = controls.onJumpTo)
    Spacer(Modifier.height(Spacing.l))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
        FilledTonalIconButton(onClick = controls.onPrevious, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Filled.SkipPrevious, contentDescription = stringResource(Res.string.previous_stretch))
        }
        PauseButton(paused = paused, onClick = controls.onTogglePause)
        FilledTonalIconButton(onClick = controls.onNext, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Filled.SkipNext, contentDescription = stringResource(Res.string.next_stretch))
        }
    }
}

/** What the person can do mid-routine, bundled so it passes down the layout in one piece. */
private class PlayerControls(
    val onTogglePause: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onJumpTo: (Int) -> Unit,
)

@Composable
private fun PauseButton(paused: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.widthIn(min = 152.dp).height(56.dp),
        shape = Shapes.pill,
        contentPadding = PaddingValues(horizontal = Spacing.xxl),
    ) {
        Crossfade(paused, animationSpec = tween(Motion.SHORT), label = "pauseIcon") { isPaused ->
            Icon(
                imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                contentDescription = null,
            )
        }
        Spacer(Modifier.width(Spacing.s))
        Text(
            text = stringResource(
                if (paused) Res.string.resume else Res.string.pause,
            ),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

private val RING_SIZE = 164.dp
private const val RING_GLIDE_MILLIS = 900
