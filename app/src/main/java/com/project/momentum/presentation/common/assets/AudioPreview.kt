package com.project.momentum.presentation.common.assets

import android.media.audiofx.Visualizer
import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlin.math.sqrt
import kotlinx.coroutines.launch

private const val TAG = "AudioPreview"

@Composable
internal fun PlaybackVisualizer(player: ExoPlayer, enabled: Boolean) {
    AudioRadialVisualizer(
        level = rememberPlaybackVisualizerLevel(player, enabled),
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun rememberPlaybackVisualizerLevel(
    player: ExoPlayer,
    enabled: Boolean,
): Float {
    val scope = rememberCoroutineScope()
    var level by remember(player) { mutableFloatStateOf(0f) }
    var currentAudioSessionId by remember(player) { mutableIntStateOf(player.audioSessionId) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                currentAudioSessionId = audioSessionId
            }
        }

        player.addListener(listener)
        currentAudioSessionId = player.audioSessionId

        onDispose {
            player.removeListener(listener)
        }
    }

    DisposableEffect(currentAudioSessionId, enabled) {
        if (!enabled || currentAudioSessionId == C.AUDIO_SESSION_ID_UNSET) {
            level = 0f
            onDispose { }
        } else {
            var visualizer: Visualizer? = null
            try {
                val newVisualizer = Visualizer(currentAudioSessionId)
                visualizer = newVisualizer
                newVisualizer.apply {
                    captureSize = Visualizer.getCaptureSizeRange()[1]
                    setDataCaptureListener(
                        object : Visualizer.OnDataCaptureListener {
                            override fun onWaveFormDataCapture(
                                visualizer: Visualizer?,
                                waveform: ByteArray?,
                                samplingRate: Int,
                            ) {
                                val nextLevel = waveform?.toRmsLevel() ?: 0f
                                scope.launch {
                                    level = nextLevel
                                }
                            }

                            override fun onFftDataCapture(
                                visualizer: Visualizer?,
                                fft: ByteArray?,
                                samplingRate: Int,
                            ) = Unit
                        },
                        Visualizer.getMaxCaptureRate() / 2,
                        true,
                        false,
                    )
                    this.enabled = true
                }
            } catch (e: RuntimeException) {
                Log.w(TAG, "Unable to attach playback visualizer", e)
                level = 0f
            }

            onDispose {
                visualizer?.let { activeVisualizer ->
                    runCatching { activeVisualizer.enabled = false }
                    runCatching { activeVisualizer.release() }
                }
            }
        }
    }

    return level
}

private fun ByteArray.toRmsLevel(): Float {
    if (isEmpty()) return 0f

    var sum = 0.0
    for (byte in this) {
        val centered = (byte.toInt() and 0xFF) - 128
        sum += centered * centered
    }

    return (sqrt(sum / size) / 128f).toFloat().coerceIn(0f, 1f)
}
