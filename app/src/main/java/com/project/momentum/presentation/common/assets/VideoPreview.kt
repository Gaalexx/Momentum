package com.project.momentum.presentation.common.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.project.momentum.presentation.contentcreation.ui.assets.RecordingBorderProgress
import kotlin.math.PI
import kotlin.math.atan2

@Composable
internal fun CircularSeekArea(
    modifier: Modifier = Modifier,
    onProgressChanged: (Float) -> Unit,
    isEditable: Boolean = true,
    content: @Composable () -> Unit,
) {
    val currentOnProgressChanged by rememberUpdatedState(onProgressChanged)

    val seekModifier = if (isEditable) {
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { offset ->
                    updateCircularProgress(
                        touch = offset,
                        size = size,
                        onProgressChanged = currentOnProgressChanged
                    )
                },
                onDrag = { change, _ ->
                    updateCircularProgress(
                        touch = change.position,
                        size = size,
                        onProgressChanged = currentOnProgressChanged
                    )
                    change.consume()
                }
            )
        }
    } else {
        Modifier
    }

    Box(modifier.then(seekModifier), contentAlignment = Alignment.Center) {
        content()
    }
}

private fun updateCircularProgress(
    touch: Offset,
    size: IntSize,
    onProgressChanged: (Float) -> Unit
) {
    if (size.width == 0 || size.height == 0) return

    val center = Offset(size.width / 2f, size.height / 2f)
    val dx = touch.x - center.x
    val dy = -(touch.y - center.y)
    if (dx == 0f && dy == 0f) return
    val turns = atan2(dx, dy) / (2f * PI.toFloat())
    onProgressChanged(if (turns < 0f) turns + 1f else turns)
}

@Composable
internal fun PostPlayer(
    uri: String,
    audio: Boolean,
    isEditable: Boolean,
    isPlaying: Boolean
) {
    val context = LocalContext.current
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val active = isPlaying && lifecycle.isAtLeast(Lifecycle.State.STARTED)
    val player = remember(context, uri) { ExoPlayer.Builder(context).build() }
    DisposableEffect(player) {
        player.setMediaItem(MediaItem.fromUri(uri))
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.prepare()
        onDispose { player.release() }
    }

    var progress by remember(player) { mutableFloatStateOf(0f) }
    LaunchedEffect(player, active) {
        player.playWhenReady = active
        while (active) {
            val duration = player.duration
            if (duration > 0) progress = player.currentPosition.toFloat() / duration
            withFrameNanos { }
        }
    }

    CircularSeekArea(
        modifier = Modifier.fillMaxSize(),
        isEditable = isEditable,
        onProgressChanged = { fraction ->
            val duration = player.duration
            if (duration > 0) player.seekTo((duration * fraction).toLong())
        }
    ) {
        Box(
            modifier = Modifier.fillMaxSize(0.95f)
                .clip(RoundedCornerShape(16))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (audio) PlaybackVisualizer(player, active)
            else PlayerSurface(player = player, modifier = Modifier.fillMaxSize())
        }
        RecordingBorderProgress(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            cornerPercent = 16
        )
    }
}

@Composable
internal fun videoThumbnailRequest(url: String): ImageRequest {
    val context = LocalContext.current
    return remember(context, url) {
        ImageRequest.Builder(context)
            .data(url)
            .videoFrameMillis(250L)
            .decoderFactory { result, options, _ ->
                VideoFrameDecoder(result.source, options)
            }
            .memoryCacheKey("video-thumbnail:$url:250")
            .crossfade(true)
            .build()
    }
}
