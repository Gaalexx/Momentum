package com.project.momentum.presentation.contentcreation.ui.assets

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import com.project.momentum.presentation.common.assets.AudioRadialVisualizer
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.common.assets.CircularSeekArea
import com.project.momentum.presentation.common.assets.rememberPlaybackProgress
import com.project.momentum.presentation.contentcreation.models.MediaTypeToSend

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
    val player = remember(context, uri) { ExoPlayer.Builder(context).build() }
    DisposableEffect(player) {
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        onDispose { player.release() }
    }
    LifecycleResumeEffect(player) {
        onPauseOrDispose { player.pause() }
    }
    val progress = rememberPlaybackProgress(player, audio)
    val playing = progress.playing

    val toggle = {
        if (player.playWhenReady && player.playbackState != Player.STATE_ENDED) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
            player.play()
        }
    }
    val playButton = @Composable {
        CircleButton(
            onClick = toggle,
            icon = if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
            contentDescription = stringResource(if (playing) R.string.share_pause else R.string.play),
            size = if (audio) 46.dp else 52.dp, iconSize = 24.dp,
            backgroundColor = if (audio) colors.surfaceBright else colors.surfaceContainer.copy(alpha = 0.9f),
            iconColor = colors.onSurface
        )
    }

    CircularSeekArea(
        modifier = Modifier.fillMaxSize(),
        isEditable = progress.duration > 0L,
        onProgressChanged = { player.seekTo((progress.duration * it).toLong()) }
    ) {
        if (audio) {
            Box(Modifier.fillMaxSize().clickable(onClick = toggle), contentAlignment = Alignment.Center) {
                val level by remember(progress, waveform) {
                    derivedStateOf {
                        val index = (progress.fraction * waveform.size).toInt().coerceAtMost(waveform.lastIndex)
                        waveform.getOrNull(index) ?: 0f
                    }
                }
                AudioRadialVisualizer(
                    level = level,
                    modifier = Modifier.fillMaxSize()
                )
                if (!playing) playButton()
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
                val seconds by remember(progress) {
                    derivedStateOf {
                        val millis = if (progress.playing || progress.position > 0f) {
                            progress.position.toLong()
                        } else progress.duration
                        (millis / 1000).toInt()
                    }
                }
                Text(
                    mediaTime(seconds), style = MaterialTheme.typography.labelMedium, color = colors.onSurface,
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                        .background(colors.surfaceContainer.copy(alpha = 0.9f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
                if (!playing) playButton()
            }
        }
        RecordingBorderProgress(
            progress = { progress.fraction }, modifier = Modifier.fillMaxSize(), cornerPercent = 10
        )
    }
}
