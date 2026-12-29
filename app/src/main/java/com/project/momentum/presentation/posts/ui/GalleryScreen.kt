package com.project.momentum.presentation.posts.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.R
import com.project.momentum.domain.media.model.MediaType
import com.project.momentum.domain.posts.model.PostData
import com.project.momentum.presentation.common.assets.DialogInfo
import com.project.momentum.presentation.common.assets.mainTopBarHeight
import com.project.momentum.presentation.common.assets.PostGridLayout
import com.project.momentum.presentation.common.assets.S3PhotoGrid
import com.project.momentum.presentation.common.theme.AuthScreenStyle
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.posts.viewmodel.GalleryEvent
import com.project.momentum.presentation.posts.viewmodel.PostGridSection
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel
import com.project.momentum.presentation.posts.viewmodel.groupByDate

@Composable
fun GalleryScreen(
    onPostClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    viewModel: PostsViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val sections by viewModel.gallerySections.collectAsStateWithLifecycle()
    val onEvent = viewModel::onEvent

    GalleryScreenContent(
        sections = sections,
        isRefreshing = uiState.isRefreshing,
        onRefresh = { onEvent(GalleryEvent.OnRefreshPosts) },
        onPostClick = onPostClick,
        onLongPostClick = { onEvent(GalleryEvent.SelectPost(it)) },
        postDialogInfo = uiState.postDialogInfo(onEvent),
        onBackClick = onBackClick,
        modifier = modifier,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
private fun GalleryScreenContent(
    sections: List<PostGridSection>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onPostClick: (Int) -> Unit,
    onLongPostClick: (String?) -> Unit,
    postDialogInfo: DialogInfo.PostDialogInfo,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val topBarHeight = mainTopBarHeight()
    val refreshState = rememberPullToRefreshState()

    PullToRefreshBox(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding(),
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = refreshState,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = refreshState,
                isRefreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = topBarHeight)
            )
        }
    ) {
        AuthScreenStyle {
            S3PhotoGrid(
                sections = sections,
                onPostClick = onPostClick,
                onLongPostClick = onLongPostClick,
                postDialogInfo = postDialogInfo,
                layout = PostGridLayout.Gallery,
                modifier = Modifier.fillMaxSize(),
                isLoading = isRefreshing && sections.isEmpty(),
                topPadding = topBarHeight,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 25.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.gallery_title),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.headlineLarge,
                        fontSize = 31.sp,
                        lineHeight = 46.sp
                    )
                }
                if (sections.isEmpty() && !isRefreshing) {
                    Text(
                        text = stringResource(R.string.no_posts_yet),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 32.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GalleryScreenPreview() = MomentumTheme {
    GalleryScreenContent(
        sections = listOf(
            PostData(
                id = "1",
                userId = "52",
                userName = "Ольга",
                title = "",
                presignedURL = "",
                mediaType = MediaType.AUDIO,
                isOwner = false,
                createdAt = "2026-03-12T10:00:00Z"
            )
        ).groupByDate(),
        isRefreshing = false,
        onRefresh = {},
        onPostClick = {},
        onLongPostClick = {},
        postDialogInfo = DialogInfo.PostDialogInfo(),
        onBackClick = {}
    )
}
