package com.project.momentum.presentation.contentcreation.capture

import android.content.Context
import android.media.MediaRecorder
import android.net.Uri
import androidx.core.net.toUri
import com.project.momentum.presentation.contentcreation.mediaconfig.AudioRecordingFormat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

class AudioCaptureController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val output = File(context.filesDir, AudioRecordingFormat.FILE_NAME)
    private var recorder: MediaRecorder? = null

    fun start() {
        val recording = MediaRecorder(context)
        try {
            recording.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.OGG)
                setOutputFile(output.absolutePath)
                setAudioEncoder(MediaRecorder.AudioEncoder.OPUS)
                setAudioChannels(AudioRecordingFormat.CHANNELS)
                setAudioEncodingBitRate(AudioRecordingFormat.BIT_RATE)
                setAudioSamplingRate(AudioRecordingFormat.SAMPLE_RATE)
                prepare()
                start()
            }
            recorder = recording
        } catch (error: Exception) {
            recording.release()
            throw error
        }
    }

    fun pause() = checkNotNull(recorder).pause()

    fun resume() = checkNotNull(recorder).resume()

    fun level(): Float = (recorder?.maxAmplitude ?: 0) / 32767f

    fun stop(): Uri? {
        val recording = recorder ?: return null
        recorder = null
        return try {
            recording.stop()
            output.toUri()
        } finally {
            recording.release()
        }
    }
}
