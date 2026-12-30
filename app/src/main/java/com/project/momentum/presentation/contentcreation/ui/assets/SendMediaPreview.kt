package com.project.momentum.presentation.contentcreation.ui.assets

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.common.assets.CircularSeekArea
import com.project.momentum.presentation.contentcreation.models.MediaTypeToSend
import kotlin.math.sqrt

@Composable
internal fun SendMediaPreview(
    uri: Uri,
    type: MediaTypeToSend,
    waveform: List<Float>,
    frozenFrame: Bitmap?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val placeholder = remember(frozenFrame) { frozenFrame?.let { BitmapPainter(it.asImageBitmap()) } }
    Box(
        modifier.clip(RoundedCornerShape(10)).background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        if (type == MediaTypeToSend.PHOTO) {
            val request = remember(uri) {
                ImageRequest.Builder(context).data(uri)
                    .memoryCachePolicy(CachePolicy.DISABLED)
                    .crossfade(100).build()
            }
            AsyncImage(
                model = request, placeholder = placeholder, error = placeholder,
                contentDescription = stringResource(R.string.gallery_photo),
                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
            )
        } else {
            PlaybackPreview(uri, type == MediaTypeToSend.AUDIO, waveform, placeholder)
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
private fun PlaybackPreview(
    uri: Uri,
    audio: Boolean,
    waveform: List<Float>,
    placeholder: BitmapPainter?
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val player = remember(uri) { ExoPlayer.Builder(context).build() }
    var playing by remember(player) { mutableStateOf(false) }
    var duration by remember(player) { mutableLongStateOf(0L) }
    var position by remember(player) { mutableLongStateOf(0L) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                playing = player.isPlaying
                duration = player.duration.coerceAtLeast(0L)
                position = player.currentPosition
            }
        }
        player.addListener(listener)
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }
    LifecycleResumeEffect(player) {
        onPauseOrDispose { player.pause() }
    }
    LaunchedEffect(player, playing) {
        while (playing) {
            withFrameNanos { position = player.currentPosition }
        }
    }

    val toggle = {
        if (player.playWhenReady && player.playbackState != Player.STATE_ENDED) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
            player.play()
        }
    }
    val seconds by remember(player) {
        derivedStateOf { ((if (position > 0L || playing) position else duration) / 1000).toInt() }
    }
    val time = mediaTime(seconds)
    val playButton = @Composable {
        CircleButton(
            onClick = toggle,
            icon = if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
            contentDescription = stringResource(if (playing) R.string.share_pause else R.string.play),
            size = if (audio) 46.dp else 52.dp, iconSize = 24.dp,
            backgroundColor = if (audio) colors.surfaceBright else colors.surfaceContainer.copy(alpha = 0.9f),
            iconColor = colors.onSurface, shadowElevation = 0.dp
        )
    }

    val progress = { position.toFloat() / duration.coerceAtLeast(1L) }
    CircularSeekArea(
        modifier = Modifier.fillMaxSize(),
        isEditable = duration > 0L,
        onProgressChanged = { player.seekTo((duration * it).toLong()) }
    ) {
        if (audio) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val compact = maxHeight < 250.dp
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    if (!compact) {
                        Icon(Icons.Outlined.Mic, null, tint = colors.onSurfaceVariant)
                        Text(stringResource(R.string.share_voice), color = colors.onSurface, style = MaterialTheme.typography.titleLarge)
                    }
                    VoiceWaveform(
                        samples = waveform, progress = progress,
                        modifier = Modifier.fillMaxWidth(0.8f).height(if (compact) 40.dp else 66.dp),
                        onSeek = { player.seekTo((duration * it).toLong()) }
                    )
                    Text(time, fontSize = if (compact) 16.sp else 24.sp, color = colors.onSurface)
                    playButton()
                }
            }
        } else {
            Box(Modifier.fillMaxSize().clickable(onClick = toggle), contentAlignment = Alignment.Center) {
                ContentFrame(
                    player = player, modifier = Modifier.fillMaxSize(),
                    surfaceType = SURFACE_TYPE_TEXTURE_VIEW, contentScale = ContentScale.Crop,
                    shutter = {
                        if (placeholder != null) {
                            Image(placeholder, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                    }
                )
                Text(
                    time, style = MaterialTheme.typography.labelMedium, color = colors.onSurface,
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                        .background(colors.surfaceContainer.copy(alpha = 0.9f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
                if (!playing) playButton()
            }
        }
        RecordingBorderProgress(
            progress = progress, modifier = Modifier.fillMaxSize(), cornerPercent = 10
        )
    }
}

@Composable
private fun VoiceWaveform(
    samples: List<Float>,
    progress: () -> Float,
    modifier: Modifier,
    onSeek: (Float) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val peak = remember(samples) { (samples.maxOrNull() ?: 0f).coerceAtLeast(0.01f) }
    val seek by rememberUpdatedState(onSeek)
    Canvas(modifier.pointerInput(Unit) {
        detectTapGestures { seek((it.x / size.width).coerceIn(0f, 1f)) }
    }) {
        val playedWidth = size.width * progress()
        val step = size.width / samples.size.coerceAtLeast(1)
        samples.forEachIndexed { index, value ->
            val x = step * (index + 0.5f)
            val h = size.height * (0.05f + 0.4f * sqrt(value / peak))
            drawLine(
                if (x < playedWidth) colors.primary else colors.onSurfaceVariant,
                Offset(x, center.y - h), Offset(x, center.y + h),
                strokeWidth = step * 0.55f, cap = StrokeCap.Round
            )
        }
    }
}
