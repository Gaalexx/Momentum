package com.project.momentum.presentation.friends.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.domain.friends.model.User
import com.project.momentum.presentation.account.ui.AccountScreen
import com.project.momentum.presentation.account.viewmodel.AccountInfoState
import com.project.momentum.presentation.posts.ui.postDialogInfo
import com.project.momentum.presentation.posts.viewmodel.GalleryEvent
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel

@Composable
fun FriendAccountRoot(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    friend: User,
    modifier: Modifier = Modifier,
    onPostClick: (Int, String) -> Unit,
    onBackClick: () -> Unit,
    postsViewModel: PostsViewModel = hiltViewModel()
) {
    val friendPosts by remember(postsViewModel, friend.id) {
        postsViewModel.getUserPostsFlow(friend.id)
    }.collectAsStateWithLifecycle()
    val onEvent = postsViewModel::onEvent
    val uiState by postsViewModel.state.collectAsStateWithLifecycle()

    AccountScreen(
        uiInfoState = AccountInfoState(
            userId = friend.id,
            name = friend.name,
            email = friend.email,
            phone = friend.phoneNumber,
            profilePhotoURL = friend.avatarUrl,
            hasPremium = friend.hasPremium
        ),
        posts = friendPosts,
        onPostClick = { postIndex -> onPostClick(postIndex, friend.id) },
        onLongPostClick = { onEvent(GalleryEvent.SelectPost(it)) },
        postDialogInfo = uiState.postDialogInfo(onEvent),
        onBackClick = onBackClick,
        modifier = modifier,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}
