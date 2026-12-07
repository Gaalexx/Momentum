package com.project.momentum.presentation.contentcreation.ui.assets

import androidx.camera.view.LifecycleCameraController
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.project.momentum.presentation.contentcreation.models.ContentCreationMode
import com.project.momentum.presentation.contentcreation.ui.CameraView
import com.project.momentum.presentation.common.assets.AudioRadialVisualizer

private val PreviewCardShape = RoundedCornerShape(60.dp)
private const val RecordingProgressStartShiftFraction = 0.3425f


@Composable
private fun CameraInactivePlaceholder(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}


@Composable
internal fun MediaCreationPreviewCard(
    modifier: Modifier = Modifier,
    mode: ContentCreationMode,
    hasCameraPermission: Boolean,
    hasMicrophonePermission: Boolean,
    progress: Float,
    audioLevel: Float,
    cameraPreviewEnabled: Boolean = true,
    controller: LifecycleCameraController
) {
    val screenHeight = LocalWindowInfo.current.containerDpSize.height
    val screenWidth = LocalWindowInfo.current.containerDpSize.width


    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .heightIn(max = screenHeight * 0.5f)
                .aspectRatio(1f)
                .clip(PreviewCardShape)
                .background(MaterialTheme.colorScheme.surface),
        ) {
            RecordingBorderProgress(
                progress = progress,
                modifier = Modifier.fillMaxSize(),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .aspectRatio(1f)
                    .clip(PreviewCardShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .align(Alignment.Center),
            ) {
                when (mode) {
                    ContentCreationMode.Camera -> {
                        when {
                            !hasCameraPermission -> {
                                PermissionPlaceholder(iconMode = ContentCreationMode.Camera)
                            }

                            cameraPreviewEnabled -> {
                                CameraView(
                                    controller = controller,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            else -> {
                                CameraInactivePlaceholder()
                            }
                        }
                    }

                    ContentCreationMode.Audio -> {
                        AudioRadialVisualizer(
                            level = audioLevel,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (!hasMicrophonePermission) {
                            PermissionPlaceholder(iconMode = ContentCreationMode.Audio)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun RecordingBorderProgress(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val progressPath = remember { PathMeasure() }
    val strokeColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier) {
        val fullPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(
                        topLeft = Offset.Zero,
                        bottomRight = Offset(size.width, size.height),
                    ),
                    cornerRadius = CornerRadius(65.dp.toPx()),
                ),
                direction = Path.Direction.Clockwise,
            )
        }

        progressPath.setPath(fullPath, forceClosed = true)
        val totalLength = progressPath.length
        val start = totalLength * RecordingProgressStartShiftFraction
        val visibleLength = totalLength * progress.coerceIn(0f, 1f)
        val end = start + visibleLength
        val segmentPath = Path()

        if (end <= totalLength) {
            progressPath.getSegment(
                startDistance = start,
                stopDistance = end,
                destination = segmentPath,
                startWithMoveTo = true,
            )
        } else {
            progressPath.getSegment(
                startDistance = start,
                stopDistance = totalLength,
                destination = segmentPath,
                startWithMoveTo = true,
            )

            val secondPart = Path()
            progressPath.getSegment(
                startDistance = 0f,
                stopDistance = end - totalLength,
                destination = secondPart,
                startWithMoveTo = true,
            )
            segmentPath.addPath(secondPart)
        }

        drawPath(
            path = segmentPath,
            color = strokeColor,
            style = Stroke(width = 8.dp.toPx()),
        )
    }
}

@Composable
private fun PermissionPlaceholder(
    iconMode: ContentCreationMode,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = when (iconMode) {
                ContentCreationMode.Camera -> Icons.Outlined.PhotoCamera
                ContentCreationMode.Audio -> Icons.Outlined.Mic
            },
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
            modifier = Modifier.size(56.dp),
        )
    }
}
