package com.project.momentum.presentation.posts.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.presentation.posts.viewmodel.GalleryEvent
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel
import com.project.momentum.presentation.posts.viewmodel.WatchPhotoEvent

@Composable
fun WatchHiddenPhotoScreenRoute(
    onGoToTakePhoto: () -> Unit,
    onGoToGallery: () -> Unit,
    postIndex: Int,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    postsViewModel: PostsViewModel = hiltViewModel()
) {

    val uiState by postsViewModel.state.collectAsStateWithLifecycle()

    val hiddenPosts by postsViewModel.hiddenPosts.collectAsStateWithLifecycle()

    WatchPhotoScreenFull(
        onGoToTakePhoto = onGoToTakePhoto,
        onGoToGallery = onGoToGallery,
        postDialogInfo = uiState.hiddenDialogInfo(postsViewModel::onEvent),
        onShowPostActions = { postsViewModel.onEvent(GalleryEvent.SelectPost(it)) },
        onReactionClick = { postId, reaction ->
            postsViewModel.onWatchPhotoEvent(
                WatchPhotoEvent.OnReactionClick(postId, reaction)
            )
        },
        onTranscript = { postId ->
            postsViewModel.onEvent(GalleryEvent.GetSpeechTranscription(postId))
        },
        postIndex = postIndex,
        posts = hiddenPosts,
        uiState = uiState,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    )
}
