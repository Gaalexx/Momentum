package com.project.momentum.presentation.contentcreation.capture

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.MirrorMode
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Recording
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.video.AudioConfig
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.project.momentum.di.IoDispatcher
import com.project.momentum.presentation.contentcreation.mediaconfig.PhotoRecordingFormat
import com.project.momentum.presentation.contentcreation.mediaconfig.VideoRecordingFormat
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.coroutines.resumeWithException
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

@ViewModelScoped
class CameraCaptureController @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher
) {

    private companion object {
        const val TAG = "CAMERA REPOSITORY"
        const val PREVIEW_MAX_EDGE = 1440
    }

    private var recording: Recording? = null

    private val _lensFacing = MutableStateFlow(CameraSelector.LENS_FACING_FRONT)
    val lensFacing = _lensFacing.asStateFlow()

    private val _torchEnabled = MutableStateFlow(false)
    val torchEnabled = _torchEnabled.asStateFlow()

    var _controller: LifecycleCameraController = LifecycleCameraController(context).apply {
        setEnabledUseCases(CameraController.IMAGE_CAPTURE or CameraController.VIDEO_CAPTURE)
        cameraSelector = CameraSelector.Builder()
            .requireLensFacing(_lensFacing.value)
            .build()
        videoCaptureMirrorMode = MirrorMode.MIRROR_MODE_ON_FRONT_ONLY
        isTapToFocusEnabled = false
    }
        private set

    fun flipCamera() {
        if (recording != null) {
            Log.e(TAG, "Flip camera error!")
            return
        }

        val newLens =
            if (_lensFacing.value == CameraSelector.LENS_FACING_BACK) {
                CameraSelector.LENS_FACING_FRONT
            } else {
                CameraSelector.LENS_FACING_BACK
            }

        val selector = CameraSelector.Builder()
            .requireLensFacing(newLens)
            .build()

        if (_controller.hasCamera(selector)) {
            if (_torchEnabled.value) toggleTorch()
            _controller.cameraSelector = selector
            _lensFacing.update {
                newLens
            }
        }
    }

    private fun hasTorch(): Boolean =
        _controller.cameraInfo?.hasFlashUnit() == true

    fun toggleTorch(): Boolean {
        val newTorchState = !torchEnabled.value

        if (hasTorch()) {
            _controller.enableTorch(newTorchState)
            _torchEnabled.update { newTorchState }
            return true
        }
        return false
    }

    suspend fun onTakePhoto(onCaptured: (Bitmap) -> Unit): Uri {
        val output = File(context.filesDir, PhotoRecordingFormat.FILE_NAME)
        val original = takePicture()
        var preview: Bitmap? = null
        try {
            preview = withContext(io) { original.toPreview() }
            onCaptured(preview)
            withContext(io) {
                FileOutputStream(output).use { out ->
                    check(original.compress(Bitmap.CompressFormat.JPEG, 100, out))
                }
            }
        } finally {
            // Small captures can be displayed directly and are still owned by the draft.
            if (original !== preview) original.recycle()
        }
        return output.toUri()
    }

    private fun Bitmap.toPreview(): Bitmap {
        val edge = maxOf(width, height)
        if (edge <= PREVIEW_MAX_EDGE) return this
        val scale = PREVIEW_MAX_EDGE.toFloat() / edge
        return Bitmap.createScaledBitmap(this, (width * scale).roundToInt(), (height * scale).roundToInt(), true)
    }

    private suspend fun takePicture(): Bitmap = suspendCancellableCoroutine { cont ->
        _controller.takePicture(
            io.asExecutor(),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val rect = image.cropRect
                        val degrees = image.imageInfo.rotationDegrees.toFloat()
                        val full = image.toBitmap()
                        val matrix = android.graphics.Matrix().apply {
                            postRotate(degrees)
                            if (_lensFacing.value == CameraSelector.LENS_FACING_FRONT) {
                                postScale(-1f, 1f)
                            }
                        }
                        val result = Bitmap.createBitmap(
                            full, rect.left, rect.top, rect.width(), rect.height(), matrix, true
                        )
                        if (result != full) {
                            full.recycle()
                        }
                        cont.resume(result) { _, b, _ -> b.recycle() }
                    } catch (e: Exception) {
                        cont.resumeWithException(e)
                    } finally {
                        image.close()
                    }

                }

                override fun onError(exception: ImageCaptureException) {
                    super.onError(exception)
                    cont.resumeWithException(exception)
                }

            }
        )
    }

    @SuppressLint("MissingPermission")
    fun startVideo(onFinalized: (Uri?) -> Unit) {
        val output = File(context.filesDir, VideoRecordingFormat.FILE_NAME)
        recording = _controller.startRecording(
            FileOutputOptions.Builder(output).build(),
            AudioConfig.create(true),
            ContextCompat.getMainExecutor(context)
        ) { event ->
            if (event is VideoRecordEvent.Finalize) {
                recording = null
                onFinalized(if (event.hasError()) null else output.toUri())
            }
        }
    }

    fun pauseVideo() = checkNotNull(recording).pause()

    fun resumeVideo() = checkNotNull(recording).resume()

    fun stopVideo() {
        recording?.stop()
    }
}
