package com.project.momentum.presentation.contentcreation.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.momentum.presentation.contentcreation.capture.AudioCaptureController
import com.project.momentum.presentation.contentcreation.capture.CameraCaptureController
import com.project.momentum.presentation.contentcreation.models.ContentCreationMode
import com.project.momentum.presentation.contentcreation.models.MediaTypeToSend
import com.project.momentum.presentation.contentcreation.models.RecordingTime
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MediaDraft(
    val type: MediaTypeToSend,
    val uri: Uri? = null,
    val waveform: List<Float> = emptyList(),
    val photo: Bitmap? = null
)

data class CameraState(
    val contentCreationMode: ContentCreationMode = ContentCreationMode.Camera,
    val torchEnabled: Boolean = false,
    val recording: RecordingTime? = null,
    val isLocked: Boolean = false,
    val level: Float = 0f,
    val draft: MediaDraft? = null,
    val takingPhoto: Boolean = false,
    val captureFailed: Boolean = false
) {
    val isRecording get() = recording != null
    val isPaused get() = recording?.paused == true
    val busy get() = takingPhoto || isRecording || draft != null
}

sealed interface CameraEvent {
    data class ChangeMode(val mode: ContentCreationMode) : CameraEvent
    data object FlipCamera : CameraEvent
    data object ToggleFlash : CameraEvent
    data object TakePhoto : CameraEvent
    data object StartRecording : CameraEvent
    data object LockRecording : CameraEvent
    data object TogglePause : CameraEvent
    data object ReleaseShutter : CameraEvent
    data object StopRecording : CameraEvent
    data object ClosePreview : CameraEvent
    data object ErrorShown : CameraEvent
}

@HiltViewModel
class MediaInputViewModel @Inject constructor(
    private val cameraCapture: CameraCaptureController,
    private val audioCapture: AudioCaptureController
) : ViewModel() {
    private val _state = MutableStateFlow(CameraState())
    val state = _state.asStateFlow()
    val controller get() = cameraCapture._controller
    private var timer: Job? = null
    private val samples = mutableListOf<Float>()
    private val audio get() = state.value.contentCreationMode == ContentCreationMode.Audio

    fun onEvent(event: CameraEvent) {
        val current = state.value
        when (event) {
            CameraEvent.ReleaseShutter -> if (current.isRecording && !current.isLocked) stopRecording()
            CameraEvent.StopRecording -> if (current.isRecording) stopRecording()
            CameraEvent.TogglePause -> current.recording?.let(::togglePause)
            CameraEvent.LockRecording -> if (current.isRecording) {
                _state.update { it.copy(isLocked = true) }
            }
            CameraEvent.ClosePreview -> if (current.draft?.uri != null) {
                _state.update { it.copy(draft = null) }
            }
            CameraEvent.ErrorShown -> _state.update { it.copy(captureFailed = false) }
            CameraEvent.FlipCamera -> if (!current.busy) {
                cameraCapture.flipCamera()
                _state.update { it.copy(torchEnabled = cameraCapture.torchEnabled.value) }
            }
            CameraEvent.ToggleFlash -> if (!current.busy && cameraCapture.toggleTorch()) {
                _state.update { it.copy(torchEnabled = cameraCapture.torchEnabled.value) }
            }
            is CameraEvent.ChangeMode -> if (!current.busy && current.contentCreationMode != event.mode) {
                if (current.torchEnabled) cameraCapture.toggleTorch()
                _state.update { it.copy(contentCreationMode = event.mode, torchEnabled = false) }
            }
            CameraEvent.TakePhoto -> if (!current.busy && !audio) takePhoto()
            CameraEvent.StartRecording -> if (!current.busy) startRecording()
        }
    }

    private fun takePhoto() {
        _state.update { it.copy(takingPhoto = true) }
        viewModelScope.launch {
            try {
                val uri = cameraCapture.onTakePhoto { photo ->
                    if (state.value.torchEnabled) cameraCapture.toggleTorch()
                    _state.update {
                        it.copy(
                            takingPhoto = false,
                            torchEnabled = false,
                            draft = MediaDraft(MediaTypeToSend.PHOTO, photo = photo)
                        )
                    }
                }
                _state.update { it.copy(draft = it.draft?.copy(uri = uri)) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("Capture", "Photo capture failed", error)
                finish(MediaDraft(MediaTypeToSend.PHOTO))
            }
        }
    }

    private fun startRecording() {
        samples.clear()
        try {
            if (audio) {
                audioCapture.start()
            } else {
                cameraCapture.startVideo { finish(MediaDraft(MediaTypeToSend.VIDEO, it)) }
            }
        } catch (error: Exception) {
            Log.e("Capture", "Recording failed", error)
            _state.update { it.copy(captureFailed = true) }
            return
        }
        runTimer(RecordingTime(SystemClock.elapsedRealtime()))
    }

    private fun runTimer(recording: RecordingTime) {
        _state.update { it.copy(recording = recording) }
        timer = viewModelScope.launch {
            while (true) {
                val remaining = RecordingTime.LIMIT_MS - recording.elapsed(SystemClock.elapsedRealtime())
                if (remaining <= 0L) {
                    stopRecording()
                    break
                }
                if (audio) {
                    val level = audioCapture.level()
                    samples.add(level)
                    _state.update { it.copy(level = level) }
                }
                delay(if (audio) minOf(remaining, 80L) else remaining)
            }
        }
    }

    private fun togglePause(recording: RecordingTime) {
        try {
            if (recording.paused) {
                if (audio) audioCapture.resume() else cameraCapture.resumeVideo()
                runTimer(recording.resume(SystemClock.elapsedRealtime()))
            } else {
                if (audio) audioCapture.pause() else cameraCapture.pauseVideo()
                timer?.cancel()
                val paused = recording.pause(SystemClock.elapsedRealtime())
                _state.update { it.copy(recording = paused, isLocked = true, level = 0f) }
            }
        } catch (error: RuntimeException) {
            Log.e("Capture", "Recorder is no longer active", error)
            stopRecording()
        }
    }

    private fun stopRecording() {
        timer?.cancel()
        if (!audio) {
            _state.update {
                it.copy(recording = null, isLocked = false, draft = MediaDraft(MediaTypeToSend.VIDEO))
            }
            cameraCapture.stopVideo()
            return
        }
        val uri = try {
            audioCapture.stop()
        } catch (error: RuntimeException) {
            Log.e("Capture", "Audio too short or unavailable", error)
            null
        }
        val bars = 34
        val waveform = if (samples.isEmpty()) emptyList() else List(bars) { index ->
            val from = index * samples.size / bars
            val until = maxOf(from + 1, (index + 1) * samples.size / bars)
            samples.subList(from, until).max()
        }
        finish(MediaDraft(MediaTypeToSend.AUDIO, uri, waveform))
    }

    private fun finish(draft: MediaDraft) {
        timer?.cancel()
        if (state.value.torchEnabled) cameraCapture.toggleTorch()
        _state.update {
            CameraState(
                contentCreationMode = it.contentCreationMode,
                draft = draft.takeIf { it.uri != null },
                captureFailed = draft.uri == null
            )
        }
    }

    override fun onCleared() {
        timer?.cancel()
        if (state.value.isRecording) stopRecording()
    }
}
