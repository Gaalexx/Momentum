package com.project.momentum.presentation.settings.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.R
import com.project.momentum.domain.posts.model.PostData
import com.project.momentum.presentation.common.assets.DialogInfo
import com.project.momentum.presentation.common.assets.PostGridLayout
import com.project.momentum.presentation.common.assets.S3PhotoGrid
import com.project.momentum.presentation.common.assets.ScreenTopBar
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews
import com.project.momentum.presentation.posts.ui.hiddenDialogInfo
import com.project.momentum.presentation.posts.viewmodel.GalleryEvent
import com.project.momentum.presentation.posts.viewmodel.PostGridSection
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel

@Composable
fun HiddenPosts(
    onPostClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    postsViewModel: PostsViewModel = hiltViewModel()
) {
    val uiState by postsViewModel.state.collectAsStateWithLifecycle()
    val posts by postsViewModel.hiddenPosts.collectAsStateWithLifecycle()

    HiddenPostsScreenContent(
        posts = posts,
        isRefreshing = uiState.isRefreshing,
        onRefresh = { postsViewModel.onEvent(GalleryEvent.OnRefreshPosts) },
        onPostClick = onPostClick,
        onLongPostClick = { postsViewModel.onEvent(GalleryEvent.SelectPost(it)) },
        postDialogInfo = uiState.hiddenDialogInfo(postsViewModel::onEvent),
        onBackClick = onBackClick,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
private fun HiddenPostsScreenContent(
    modifier: Modifier = Modifier,
    posts: List<PostData>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onPostClick: (Int) -> Unit,
    onLongPostClick: (String?) -> Unit,
    postDialogInfo: DialogInfo.Hidden,
    onBackClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    Column(
        modifier = modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .safeDrawingPadding()
    ) {
        ScreenTopBar(R.string.settings_hidden_posts, onBackClick)
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh
        ) {
            S3PhotoGrid(
                sections = listOf(PostGridSection(posts)),
                onPostClick = onPostClick,
                onLongPostClick = onLongPostClick,
                postDialogInfo = postDialogInfo,
                modifier = Modifier.fillMaxSize(),
                layout = PostGridLayout.Hidden,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    }
}

@PhonePreviews
@Composable
fun HiddenPostsScreenContentPreview() = MomentumTheme {
    HiddenPostsScreenContent(
        posts = listOf(),
        isRefreshing = false,
        onRefresh = {},
        onPostClick = {},
        onLongPostClick = {},
        postDialogInfo = DialogInfo.Hidden(),
        onBackClick = {}
    )
}
