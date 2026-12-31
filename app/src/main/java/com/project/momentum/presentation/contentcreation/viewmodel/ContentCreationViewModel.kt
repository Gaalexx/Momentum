package com.project.momentum.presentation.contentcreation.viewmodel

import android.content.ContentResolver
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.momentum.di.IoDispatcher
import com.project.momentum.domain.friends.model.User
import com.project.momentum.domain.friends.repository.FriendsRepository
import com.project.momentum.domain.media.model.MediaType
import com.project.momentum.domain.media.model.PostInformation
import com.project.momentum.domain.media.repository.MediaUploadRepository
import com.project.momentum.presentation.contentcreation.mediaconfig.AudioRecordingFormat
import com.project.momentum.presentation.contentcreation.mediaconfig.PhotoRecordingFormat
import com.project.momentum.presentation.contentcreation.mediaconfig.VideoRecordingFormat
import com.project.momentum.presentation.contentcreation.models.MediaTypeToSend
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UploadState {
    data object Idle : UploadState
    data class Uploading(val progress: Int? = null) : UploadState
    data object Success : UploadState
    data object Error : UploadState
}

@HiltViewModel
class ContentCreationViewModel @Inject constructor(
    private val uploaderRepo: MediaUploadRepository,
    private val friendsRepo: FriendsRepository,
    private val resolver: ContentResolver,
    @IoDispatcher private val io: CoroutineDispatcher
) : ViewModel() {
    private val _state = MutableStateFlow<UploadState>(UploadState.Idle)
    val state = _state.asStateFlow()

    suspend fun loadRecipients(): List<User> = friendsRepo.getAllFriends()

    fun reset() {
        if (_state.value !is UploadState.Uploading) _state.value = UploadState.Idle
    }

    suspend fun discardContent(uri: Uri) {
        if (uri.scheme == ContentResolver.SCHEME_FILE) {
            uploaderRepo.discardContent(uri.toString())
        }
        reset()
    }

    fun send(uri: Uri, type: MediaTypeToSend, caption: String, receiverIds: List<String>) {
        if (receiverIds.isEmpty() || _state.value is UploadState.Uploading || _state.value == UploadState.Success) return
        _state.value = UploadState.Uploading(0)
        viewModelScope.launch {
            try {
                val post = withContext(io) {
                    val (mime, mediaType) = when (type) {
                        MediaTypeToSend.PHOTO -> PhotoRecordingFormat.STORAGE_MIME_TYPE to MediaType.IMAGE
                        MediaTypeToSend.VIDEO -> VideoRecordingFormat.STORAGE_MIME_TYPE to MediaType.VIDEO
                        MediaTypeToSend.AUDIO -> AudioRecordingFormat.UPLOAD_MIME_TYPE to MediaType.AUDIO
                    }
                    val size = resolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: 0L
                    PostInformation(
                        uri = uri.toString(), mimeType = mime, mediaType = mediaType,
                        size = size.coerceAtLeast(0L), label = caption, receiverIds = receiverIds
                    )
                }
                uploaderRepo.sendContent(post) { sent, total ->
                    val percent = total?.takeIf { it > 0 }?.let { ((sent * 100L) / it).toInt().coerceIn(0, 95) }
                    _state.value = UploadState.Uploading(percent)
                }
                _state.value = UploadState.Success
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Log.e("ContentUpload", "Could not send media", error)
                _state.value = UploadState.Error
            }
        }
    }
}
