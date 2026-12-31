package com.project.momentum.presentation.common.assets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.media3.common.Player

internal class PlaybackProgress : Player.Listener {
    private var lastFrame = 0L
    var playing by mutableStateOf(false)
        private set
    var duration by mutableLongStateOf(0L)
        private set
    var position by mutableFloatStateOf(0f)
        private set

    val fraction get() = if (duration > 0) (position / duration).coerceIn(0f, 1f) else 0f

    override fun onEvents(player: Player, events: Player.Events) {
        if (!player.isPlaying || !playing || events.contains(Player.EVENT_POSITION_DISCONTINUITY)) {
            position = player.currentPosition.toFloat()
            lastFrame = 0L
        }
        duration = player.duration.coerceAtLeast(0L)
        playing = player.isPlaying
    }

    suspend fun track(player: Player, audio: Boolean) {
        while (playing) {
            withFrameNanos { frame ->
                if (!playing) return@withFrameNanos
                val actual = player.currentPosition.toFloat()
                position = if (audio && lastFrame != 0L && duration > 0) {
                    // Audio timestamps can advance in batches. Correct small differences gradually.
                    val delta = (frame - lastFrame) / 1_000_000f * player.playbackParameters.speed
                    val expected = position + delta
                    val correction = (actual - expected).coerceIn(-delta, delta) * 0.1f
                    (expected + correction).coerceAtMost(minOf(duration.toFloat(), actual + 80f))
                } else actual
                lastFrame = frame
            }
        }
    }
}

@Composable
internal fun rememberPlaybackProgress(player: Player, audio: Boolean): PlaybackProgress {
    val progress = remember(player) { PlaybackProgress() }
    DisposableEffect(player) {
        player.addListener(progress)
        onDispose { player.removeListener(progress) }
    }
    LaunchedEffect(player, audio, progress.playing) {
        progress.track(player, audio)
    }
    return progress
}
