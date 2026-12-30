package com.project.momentum.presentation.contentcreation.ui.assets

import android.os.SystemClock
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.AudioRadialVisualizer
import com.project.momentum.presentation.contentcreation.models.ContentCreationMode
import com.project.momentum.presentation.contentcreation.models.RecordingTime
import com.project.momentum.presentation.contentcreation.ui.CameraView
import com.project.momentum.presentation.contentcreation.viewmodel.CameraState
import java.text.NumberFormat

@Composable
internal fun MediaCreationPreviewCard(
    state: CameraState,
    hasPermission: Boolean,
    controller: LifecycleCameraController,
    onOpenSettings: () -> Unit,
    onStreamChanged: (PreviewView?) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val camera = state.contentCreationMode == ContentCreationMode.Camera
    Box(modifier.clip(RoundedCornerShape(if (camera) 10 else 16)).background(colors.surfaceVariant)) {
        when {
            !hasPermission -> PermissionPlaceholder(camera, onOpenSettings)
            camera -> {
                CameraView(controller, onStreamChanged, Modifier.fillMaxSize())
                if (state.draft != null) return@Box
                val shutterShade by animateFloatAsState(
                    if (state.takingPhoto) 0.35f else 0f, tween(80), label = "Shutter"
                )
                if (shutterShade > 0f) {
                    Box(Modifier.fillMaxSize().background(colors.scrim.copy(alpha = shutterShade)))
                }
                ZoomIndicator(
                    controller = controller,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
                )
            }
            else -> AudioRadialVisualizer(level = state.level, modifier = Modifier.fillMaxSize())
        }
        state.recording?.let {
            RecordingOverlay(it, if (camera) 10 else 16)
        }
    }
}

@Composable
private fun ZoomIndicator(controller: LifecycleCameraController, modifier: Modifier = Modifier) {
    val zoom by remember(controller) { controller.zoomState.asFlow() }
        .collectAsStateWithLifecycle(initialValue = controller.zoomState.value)
    val ratio = zoom?.zoomRatio ?: return
    val format = remember { NumberFormat.getNumberInstance().apply { maximumFractionDigits = 1 } }
    val colors = MaterialTheme.colorScheme
    Text(
        text = "${format.format(ratio)}×",
        modifier = modifier.widthIn(min = 52.dp)
            .background(colors.surfaceContainer.copy(alpha = 0.9f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelMedium,
        color = colors.onSurface,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun RecordingOverlay(recording: RecordingTime, cornerPercent: Int) {
    val colors = MaterialTheme.colorScheme
    val elapsed = remember(recording) {
        mutableLongStateOf(recording.elapsed(SystemClock.elapsedRealtime()))
    }
    LaunchedEffect(recording) {
        while (!recording.paused && elapsed.longValue < RecordingTime.LIMIT_MS) {
            withFrameNanos { elapsed.longValue = recording.elapsed(SystemClock.elapsedRealtime()) }
        }
    }
    val seconds by remember(elapsed) { derivedStateOf { (elapsed.longValue / 1000L).toInt() } }
    Box(Modifier.fillMaxSize()) {
        RecordingBorderProgress(
            progress = { elapsed.longValue.toFloat() / RecordingTime.LIMIT_MS },
            modifier = Modifier.fillMaxSize(),
            cornerPercent = cornerPercent
        )
        Row(
            Modifier.align(Alignment.TopCenter).padding(top = 15.dp)
                .background(colors.surfaceContainer.copy(alpha = 0.95f), CircleShape)
                .padding(horizontal = 16.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (recording.paused) {
                Icon(Icons.Outlined.Pause, null, Modifier.size(14.dp), tint = colors.onSurface)
            } else {
                Box(Modifier.size(8.dp).background(colors.error, CircleShape))
            }
            Text(mediaTime(seconds), color = colors.onSurface, style = MaterialTheme.typography.labelMedium)
        }
    }
}

internal fun mediaTime(seconds: Int) = "%02d:%02d".format(seconds / 60, seconds % 60)

@Composable
private fun PermissionPlaceholder(camera: Boolean, onOpenSettings: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxHeight < 250.dp
        Column(
            Modifier.fillMaxSize().clickable(onClick = onOpenSettings).padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp, Alignment.CenterVertically)
        ) {
            Icon(
                if (camera) Icons.Outlined.PhotoCamera else Icons.Outlined.MicOff,
                null,
                Modifier.size(if (compact) 42.dp else 68.dp)
                    .background(colors.surfaceBright, CircleShape)
                    .padding(if (compact) 10.dp else 20.dp),
                tint = colors.onSurfaceVariant
            )
            Text(
                stringResource(if (camera) R.string.capture_no_camera else R.string.capture_no_mic),
                color = colors.onSurface, style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Text(
                stringResource(if (camera) R.string.capture_allow_camera else R.string.capture_allow_mic),
                color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
                fontSize = 15.sp, lineHeight = 20.sp, textAlign = TextAlign.Center
            )
        }
    }
}

private const val RecordingProgressStartShiftFraction = 0.3425f

@Composable
fun RecordingBorderProgress(progress: Float, modifier: Modifier = Modifier) {
    RecordingBorderProgress(progress = { progress }, modifier = modifier)
}

@Composable
internal fun RecordingBorderProgress(
    progress: () -> Float,
    modifier: Modifier,
    cornerPercent: Int? = null
) {
    val currentProgress by rememberUpdatedState(progress)
    val color = MaterialTheme.colorScheme.primary
    Spacer(modifier.drawWithCache {
        val stroke = Stroke(width = 8.dp.toPx())
        val inset = if (cornerPercent == null) 0f else stroke.width / 2f
        val radius = cornerPercent?.let { size.minDimension * it / 100f - inset } ?: 65.dp.toPx()
        val path = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(Offset(inset, inset), Offset(size.width - inset, size.height - inset)),
                    cornerRadius = CornerRadius(radius.coerceAtLeast(0f))
                ),
                direction = Path.Direction.Clockwise
            )
        }
        val measure = PathMeasure().apply { setPath(path, forceClosed = true) }
        val start = measure.length * RecordingProgressStartShiftFraction
        val segment = Path()
        onDrawBehind {
            val end = start + measure.length * currentProgress().coerceIn(0f, 1f)
            segment.reset()
            measure.getSegment(start, minOf(end, measure.length), segment, true)
            if (end > measure.length) {
                measure.getSegment(0f, end - measure.length, segment, true)
            }
            drawPath(segment, color, style = stroke)
        }
    })
}
