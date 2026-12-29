package com.project.momentum.presentation.posts.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.momentum.domain.auth.repository.UserSession
import com.project.momentum.domain.posts.model.PostData
import com.project.momentum.domain.posts.model.ReactionData
import com.project.momentum.domain.posts.model.ReactionType
import com.project.momentum.domain.posts.repository.PostsRepository
import com.project.momentum.domain.posts.usecase.TranscribePostUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

data class PostsState(
    val posts: List<PostData> = emptyList(),
    val hiddenPosts: List<String> = emptyList(),
    val isRefreshing: Boolean = false,
    val currentUserId: String = "",
    val selectedPostId: String? = null
) {
    val selectedPost = selectedPostId?.let { id -> posts.firstOrNull { it.id == id } }
}

sealed interface GalleryEvent {
    data object OnLoadPosts : GalleryEvent
    data object OnRefreshPosts : GalleryEvent
    data class OnLocalLoadPosts(val posts: List<PostData>) : GalleryEvent
    data object OnDeletePost : GalleryEvent
    data object OnHidePost : GalleryEvent
    data object OnShowPost : GalleryEvent
    data class SelectPost(val postId: String?) : GalleryEvent
    data class GetSpeechTranscription(val postId: String) : GalleryEvent
}

sealed interface WatchPhotoEvent {
    data class OnReactionClick(
        val postId: String,
        val reaction: ReactionType,
    ) : WatchPhotoEvent
}

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val repo: PostsRepository,
    private val transcribePost: TranscribePostUseCase,
    private val sessionManager: UserSession
) : ViewModel() {

    companion object {
        const val TAG = "PostsViewModel"
    }

    private val _state = MutableStateFlow(PostsState())
    val state = _state.asStateFlow()

    val shownPosts = postsFlow(hidden = false)
    val hiddenPosts = postsFlow(hidden = true)
    internal val gallerySections = shownPosts
        .map { it.groupByDate() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        loadAllPosts()
        _state.update {
            it.copy(currentUserId = getCurrentUserId())
        }
    }

    fun onEvent(event: GalleryEvent) {
        when (event) {
            GalleryEvent.OnLoadPosts -> loadAllPosts()
            GalleryEvent.OnRefreshPosts -> refreshPosts()
            is GalleryEvent.OnLocalLoadPosts -> loadLocalPosts(event)
            GalleryEvent.OnDeletePost -> withSelectedPost(::deletePost)
            GalleryEvent.OnHidePost -> withSelectedPost(::hidePost)
            GalleryEvent.OnShowPost -> withSelectedPost(::showPost)
            is GalleryEvent.SelectPost -> _state.update { it.copy(selectedPostId = event.postId) }
            is GalleryEvent.GetSpeechTranscription -> getSpeechTranscription(event)
        }
    }

    fun onWatchPhotoEvent(event: WatchPhotoEvent) {
        when (event) {
            is WatchPhotoEvent.OnReactionClick -> try {
                onReactionClick(event)
            } catch (e: Exception) {
                Log.e(TAG, "Error on reaction click ${e.message ?: ""}", e)
                //TODO: notice user about error
            }
        }
    }

    private fun changePostTranscription(postId: String, transcription: String?) {
        _state.update { state ->
            state.copy(
                posts = state.posts.map { post ->
                    if (post.id == postId) {
                        post.copy(transcription = transcription)
                    } else {
                        post
                    }
                }
            )
        }
    }

    private fun getSpeechTranscription(event: GalleryEvent.GetSpeechTranscription) {
        val post = _state.value.posts.find { it -> it.id == event.postId }
        if (post?.transcription == "" || post?.transcription == null) {
            viewModelScope.launch {
                val postId = event.postId

                try {
                    changePostTranscription(postId, null)

                    val transcription = transcribePost(postId)

                    changePostTranscription(postId, transcription)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Error getting transcription ${e.message ?: ""}", e)
                    changePostTranscription(postId, null)
                }
            }
        }
    }

    private fun withSelectedPost(action: (String) -> Unit) {
        val selectedPost = _state.getAndUpdate { it.copy(selectedPostId = null) }.selectedPost
        if (selectedPost != null) action(selectedPost.id)
    }

    private fun deletePost(postId: String) {
        viewModelScope.launch {
            try {
                if (repo.deletePost(postId)) {
                    _state.update { it.copy(posts = it.posts.filter { post -> post.id != postId }) }
                } else {
                    Log.e(TAG, "Unknown error while deleting post")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting post ${e.message ?: ""}", e)
            }
        }
    }

    private fun hidePost(postId: String) {
        _state.update {
            it.copy(hiddenPosts = it.hiddenPosts + postId)
        }

        viewModelScope.launch {
            try {
                if (!repo.hidePost(postId)) {
                    _state.update { it.copy(hiddenPosts = it.hiddenPosts - postId) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error hiding post ${e.message ?: ""}", e)
                _state.update { it.copy(hiddenPosts = it.hiddenPosts - postId) }
            }
        }
    }

    private fun showPost(postId: String) {
        _state.update {
            it.copy(hiddenPosts = it.hiddenPosts - postId)
        }

        viewModelScope.launch {
            try {
                if (!repo.showPost(postId)) {
                    _state.update { it.copy(hiddenPosts = it.hiddenPosts + postId) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error showing post ${e.message ?: ""}", e)
                _state.update { it.copy(hiddenPosts = it.hiddenPosts + postId) }
            }
        }
    }

    private fun onReactionClick(event: WatchPhotoEvent.OnReactionClick) {
        _state.update { state ->
            if (state.selectedPostId == event.postId) state.copy(selectedPostId = null) else state
        }
        val currentUserId = sessionManager.getUserId()
            ?: throw Exception("PostsViewModel:onReactionClick: Unauthorized user cant see reactions") // TODO: custom Exception

        val post = _state.value.posts.find { it.id == event.postId }
            ?: throw Exception("PostsViewModel:onReactionClick: no such post to react")


        //TODO: если часто добавлять или удалять реакции и проблемы с сетью
        // то отображается некорректное состояние например:
        // удалились реакции на клиенте но на сервере всё ещё ошибка
        // и при обновлении постов будет несоответствие состояний
        // (из ниоткуда появятся вроде как удаленные реакции)

        if (post.reactions?.find { it.emoji == event.reaction }
                ?.users?.any { it == currentUserId } ?: false) {
            deleteReaction(currentUserId, post, event.reaction)
        } else {
            sendReaction(currentUserId, post, event.reaction)
        }
    }

    private fun deleteReaction(userId: String, oldPost: PostData, currentReaction: ReactionType) {
        val postId = oldPost.id

        _state.update { state ->
            state.copy(
                posts = state.posts.map { post ->
                    if (post.id == postId) {
                        if (post.reactions?.any { it.emoji == currentReaction } ?: false) {
                            post.copy(
                                reactions = post.reactions.mapNotNull { reaction ->
                                    if (reaction.emoji == currentReaction) {
                                        if (reaction.users.size > 1) {
                                            reaction.copy(
                                                users = reaction.users - userId
                                            )
                                        } else null
                                    } else reaction
                                }
                            )
                        } else throw Exception("PostsViewModel:deleteReaction: no such reaction or reactions == null")
                    } else post
                }
            )
        }
        viewModelScope.launch {
            try {
                if (!repo.deleteReaction(postId, currentReaction)) {
                    restoreReactions(oldPost)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting reaction ${e.message ?: ""}", e)
                restoreReactions(oldPost)
            }
        }
    }

    private fun sendReaction(userId: String, oldPost: PostData, currentReaction: ReactionType) {
        val postId = oldPost.id

        _state.update { state ->
            state.copy(
                posts = state.posts.map { post ->
                    if (post.id == postId) {
                        if ((post.reactions ?: listOf()).any { it.emoji == currentReaction }) {
                            post.copy(
                                reactions = (post.reactions ?: listOf()).map { reaction ->
                                    if (reaction.emoji == currentReaction) {
                                        reaction.copy(
                                            users = reaction.users + listOf(userId)
                                        )
                                    } else reaction
                                }
                            )
                        } else {
                            post.copy(
                                reactions = (post.reactions ?: listOf()) + listOf(
                                    ReactionData(
                                        currentReaction,
                                        users = listOf(userId)
                                    )
                                )
                            )
                        }

                    } else post
                }
            )
        }
        viewModelScope.launch {
            try {
                if (!repo.sendReaction(postId, currentReaction)) {
                    restoreReactions(oldPost)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending reaction ${e.message ?: ""}", e)
                restoreReactions(oldPost)
            }
        }
    }

    private fun restoreReactions(previous: PostData) {
        _state.update { state ->
            state.copy(
                posts = state.posts.map { post ->
                    if (post.id == previous.id) post.copy(reactions = previous.reactions) else post
                }
            )
        }
    }

    private fun getCurrentUserId(): String =
        sessionManager.getUserId() ?: throw Exception("Unauthenticated")

    private suspend fun postsUpdate() {
        val posts = repo.getAllPosts()
        _state.update {
            it.copy(posts = posts)
        }
    }

    private suspend fun hiddenPostsUpdate() {
        val posts = repo.getHiddenPosts()
        _state.update {
            it.copy(hiddenPosts = posts)
        }
    }

    private fun loadLocalPosts(event: GalleryEvent.OnLocalLoadPosts) {
        viewModelScope.launch {
            _state.update {
                it.copy(posts = event.posts)
            }
        }
    }

    private fun loadAllPosts() {
        viewModelScope.launch {
            postsUpdate()
            hiddenPostsUpdate()
        }
    }

    private fun refreshPosts() {
        viewModelScope.launch {
            _state.update {
                it.copy(isRefreshing = true)
            }
            postsUpdate()
            hiddenPostsUpdate()
            _state.update {
                it.copy(isRefreshing = false)
            }
        }
    }

    fun getUserPostsFlow(userId: String): StateFlow<List<PostData>> {
        return shownPosts
            .map { posts -> posts.filter { it.userId == userId } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    private fun postsFlow(hidden: Boolean): StateFlow<List<PostData>> {
        return state
            .map { it.posts to it.hiddenPosts }
            .distinctUntilChanged()
            .map { (posts, hiddenIds) ->
                val hiddenPostIds = hiddenIds.toSet()
                posts.filter { (it.id in hiddenPostIds) == hidden }
                    .sortedByDescending { it.createdAtInstantOrNull() ?: Instant.MIN }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }
}
