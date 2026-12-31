package com.project.momentum.presentation.contentcreation.ui.assets

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.contentcreation.models.ContentCreationMode
import com.project.momentum.presentation.contentcreation.viewmodel.CameraEvent
import com.project.momentum.presentation.contentcreation.viewmodel.CameraState

internal val CreationModeSwitcherHeight = 48.dp
internal val ShutterSize = 104.dp
internal val ShutterInset = 2.dp

@Composable
internal fun CreationModeSwitcher(
    mode: ContentCreationMode,
    enabled: Boolean,
    onModeChange: (ContentCreationMode) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.widthIn(max = dimensionResource(R.dimen.capture_controls_max_width)).fillMaxWidth(0.82f)
            .height(IntrinsicSize.Min).heightIn(min = CreationModeSwitcherHeight)
            .background(colors.surfaceVariant, CircleShape)
            .padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        ContentCreationMode.entries.forEach { item ->
            val selected = mode == item
            val camera = item == ContentCreationMode.Camera
            val tint = if (selected && enabled) colors.onSurface else colors.onSurfaceVariant
            Row(
                Modifier.weight(1f).fillMaxHeight().clip(CircleShape)
                    .background(if (selected) colors.surfaceBright else Color.Transparent)
                    .selectable(selected, enabled = enabled, role = Role.Tab) { onModeChange(item) },
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (camera) Icons.Outlined.PhotoCamera else Icons.Outlined.Mic,
                    null, Modifier.size(19.dp), tint
                )
                Text(
                    stringResource(if (camera) R.string.capture_camera else R.string.capture_audio),
                    color = tint, style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun RecordingControls(
    state: CameraState,
    enabled: Boolean,
    hasFlash: Boolean,
    onEvent: (CameraEvent) -> Unit,
    onMissingMic: () -> Unit,
    hasMicrophone: Boolean
) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.widthIn(max = dimensionResource(R.dimen.capture_controls_max_width)).fillMaxWidth(0.85f), contentAlignment = Alignment.Center) {
        CaptureButton(state, enabled, onEvent, onMissingMic, hasMicrophone)
        if (state.isRecording) {
            CircleButton(
                onClick = { onEvent(CameraEvent.TogglePause) },
                icon = if (state.isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                contentDescription = stringResource(
                    if (state.isPaused) R.string.capture_resume else R.string.capture_pause
                ),
                modifier = Modifier.align(Alignment.CenterStart),
                size = 52.dp, iconSize = 26.dp, iconColor = colors.onSurface,
            )
            CircleButton(
                onClick = { onEvent(CameraEvent.LockRecording) },
                icon = if (state.isLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                contentDescription = stringResource(
                    if (state.isLocked) R.string.capture_locked else R.string.capture_lock
                ),
                modifier = Modifier.align(Alignment.CenterEnd),
                enabled = !state.isLocked,
                size = 52.dp, iconSize = 22.dp,
                iconColor = if (state.isLocked) colors.primary else colors.onSurfaceVariant
            )
        } else if (state.contentCreationMode == ContentCreationMode.Camera) {
            CircleButton(
                onClick = { onEvent(CameraEvent.ToggleFlash) },
                icon = if (state.torchEnabled) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                contentDescription = stringResource(R.string.icon_flash),
                modifier = Modifier.align(Alignment.CenterStart),
                enabled = enabled && hasFlash,
                size = 52.dp, iconSize = 24.dp,
                backgroundColor = if (state.torchEnabled) colors.primary else colors.surfaceVariant,
                iconColor = when {
                    !enabled || !hasFlash -> colors.onSurface.copy(alpha = 0.38f)
                    state.torchEnabled -> colors.onPrimary
                    else -> colors.onSurface
                }
            )
            CircleButton(
                onClick = { onEvent(CameraEvent.FlipCamera) },
                icon = Icons.Outlined.Cameraswitch,
                contentDescription = stringResource(R.string.icon_flip_camera),
                modifier = Modifier.align(Alignment.CenterEnd),
                enabled = enabled,
                size = 52.dp, iconSize = 24.dp,
                iconColor = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.38f)
            )
        }
    }
}

@Composable
private fun CaptureButton(
    state: CameraState,
    enabled: Boolean,
    onEvent: (CameraEvent) -> Unit,
    onMissingMic: () -> Unit,
    hasMicrophone: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val current by rememberUpdatedState(state)
    val dispatch by rememberUpdatedState(onEvent)
    val haptic = LocalHapticFeedback.current
    val action = when {
        state.isRecording -> R.string.capture_stop
        state.contentCreationMode == ContentCreationMode.Audio -> R.string.capture_start
        else -> R.string.capture_photo
    }
    val label = stringResource(action)
    val recordLabel = stringResource(R.string.capture_start)
    val diameter by animateDpAsState(
        when {
            state.isLocked -> 34.dp
            state.isRecording -> 62.dp
            else -> 80.dp
        }, label = "Shutter size"
    )
    val radius by animateDpAsState(if (state.isLocked) 8.dp else 40.dp, label = "Shutter radius")
    Box(
        Modifier.size(ShutterSize)
            .semantics {
                role = Role.Button
                if (enabled && hasMicrophone && action == R.string.capture_photo) {
                    onLongClick(recordLabel) {
                        onEvent(CameraEvent.StartRecording)
                        onEvent(CameraEvent.LockRecording)
                        true
                    }
                }
                if (!enabled) disabled()
                else onClick(label) {
                    when (action) {
                        R.string.capture_stop -> onEvent(CameraEvent.StopRecording)
                        R.string.capture_start -> {
                            onEvent(CameraEvent.StartRecording)
                            onEvent(CameraEvent.LockRecording)
                        }
                        else -> onEvent(CameraEvent.TakePhoto)
                    }
                    true
                }
            }
            .pointerInput(enabled, state.contentCreationMode, hasMicrophone) {
                if (!enabled) return@pointerInput
                val lockDistance = 56.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    if (current.isLocked) {
                        waitForUpOrCancellation()?.let {
                            it.consume()
                            dispatch(CameraEvent.StopRecording)
                        }
                        return@awaitEachGesture
                    }
                    val tap = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                        waitForUpOrCancellation()?.also { it.consume() } != null
                    }
                    if (tap != null) {
                        if (tap) {
                            if (current.contentCreationMode == ContentCreationMode.Camera) {
                                dispatch(CameraEvent.TakePhoto)
                            } else {
                                dispatch(CameraEvent.StartRecording)
                                dispatch(CameraEvent.LockRecording)
                            }
                        }
                        return@awaitEachGesture
                    }
                    if (!hasMicrophone) {
                        onMissingMic()
                        return@awaitEachGesture
                    }
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    dispatch(CameraEvent.StartRecording)
                    var locked = false
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        change.consume()
                        if (!locked && down.position.y - change.position.y >= lockDistance) {
                            locked = true
                            dispatch(CameraEvent.LockRecording)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        if (!change.pressed) break
                    }
                    dispatch(CameraEvent.ReleaseShutter)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(ShutterSize - ShutterInset * 2)
                .background(colors.surfaceVariant, CircleShape)
                .border(
                    if (state.isRecording) 3.dp else 1.dp,
                    if (state.isRecording) colors.primary else colors.outline,
                    CircleShape
                )
        )
        Box(
            Modifier.size(diameter).background(
                Color.White.copy(alpha = if (enabled) 1f else 0.3f),
                RoundedCornerShape(radius)
            )
        )
    }
}

@Composable
internal fun MomentsSwipeIndicator() {
    Icon(
        Icons.Outlined.KeyboardArrowUp,
        contentDescription = stringResource(R.string.capture_moments),
        modifier = Modifier.size(36.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
