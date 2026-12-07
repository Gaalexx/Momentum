package com.project.momentum.presentation.contentcreation.ui.assets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cached
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.contentcreation.models.ContentCreationMode
import com.project.momentum.presentation.contentcreation.structures.SwipeOffsetHolder
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.common.assets.MyBigCircleForMainScreenActionAdaptive


@Composable
internal fun MyMediaCreationModeSwitcher(
    mode: ContentCreationMode,
    enabled: Boolean,
    onModeChange: (ContentCreationMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = 30.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ModeCircleButton(
            selected = mode == ContentCreationMode.Camera,
            enabled = enabled,
            onClick = { onModeChange(ContentCreationMode.Camera) },
            icon = Icons.Outlined.PhotoCamera,
        )
        ModeCircleButton(
            selected = mode == ContentCreationMode.Audio,
            enabled = enabled,
            onClick = { onModeChange(ContentCreationMode.Audio) },
            icon = Icons.Outlined.Mic,
        )
    }
}


@Composable
private fun ModeCircleButton(
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
) {
    val activeAlpha = if (enabled) 1f else 0.45f
    CircleButton(
        size = 60.dp,
        onClick = onClick,
        icon = icon,
        backgroundColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        iconColor = (if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = activeAlpha),
        enabled = enabled,
    )
}


@Composable
internal fun CameraBottomControls(
    torchEnabled: Boolean,
    captureEnabled: Boolean,
    onToggleTorch: () -> Unit,
    onTakePhoto: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onFlipCamera: () -> Unit,
    isRecording: Boolean = false,
    modifier: Modifier = Modifier,
    offsetHolder: SwipeOffsetHolder
) {
    val iconTint = if (captureEnabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    }


    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onToggleTorch,
            enabled = captureEnabled,
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterVertically),
        ) {
            Icon(
                imageVector = Icons.Outlined.WbSunny,
                contentDescription = stringResource(R.string.icon_flash),
                tint = if (torchEnabled) MaterialTheme.colorScheme.primary else iconTint,
                modifier = Modifier.fillMaxSize(0.8f),
            )
        }

        Box(modifier = Modifier.weight(1.5f), contentAlignment = Alignment.Center) {
            MyBigCircleForMainScreenActionAdaptive(
                onClick = onTakePhoto,
                onLongPressStart = onStartRecording,
                onLongPressEnd = onStopRecording,
                enabled = captureEnabled,
                isRecording = isRecording,
                offsetHolder = offsetHolder,
                modifier = Modifier
                    .aspectRatio(1f)//.align(Alignment.Center),
            )
        }


        IconButton(
            onClick = if (isRecording) {
                {}
            } else onFlipCamera,
            enabled = captureEnabled,
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterVertically),
        ) {
            Icon(
                imageVector = Icons.Outlined.Cached,
                contentDescription = stringResource(R.string.icon_flip_camera),
                tint = if (isRecording) iconTint.copy(alpha = 0.4f) else iconTint,
                modifier = Modifier.fillMaxSize(0.8f),
            )
        }
    }
}

@Composable
internal fun AudioBottomControls(
    enabled: Boolean,
    isRecording: Boolean,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    modifier: Modifier = Modifier,
    offsetHolder: SwipeOffsetHolder
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        MyBigCircleForMainScreenActionAdaptive(
            onClick = {},
            modifier = Modifier
                .align(Alignment.Center)
                .aspectRatio(1f),
            onLongPressStart = onStartRecording,
            onLongPressEnd = onStopRecording,
            enabled = enabled,
            isRecording = isRecording,
            offsetHolder = offsetHolder
        )
    }
}

@Composable
internal fun GalleryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowUp,
            contentDescription = stringResource(R.string.gallery_title),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.size(34.dp),
        )
    }
}
