package com.project.momentum.presentation.cameracontentpager.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.presentation.contentcreation.models.ContentCreationMode
import com.project.momentum.presentation.contentcreation.models.MediaTypeToSend
import com.project.momentum.presentation.contentcreation.ui.MyMediaCreationRoot
import com.project.momentum.presentation.common.assets.mainTopBarHeight
import com.project.momentum.presentation.contentcreation.viewmodel.MediaInputViewModel
import com.project.momentum.presentation.posts.ui.NoPostsYet
import com.project.momentum.presentation.posts.ui.WatchPhotoScreenRouteForMain
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel
import kotlinx.coroutines.launch


enum class MainScreenPage(val curPage: Int) {
    CONTENT_CREATION(0),
    MEDIA_VIEW(1)
}


@Composable
fun CameraContentPager(
    mainScreenPage: MainScreenPage = MainScreenPage.CONTENT_CREATION,
    initialMode: ContentCreationMode = ContentCreationMode.Camera,
    onGoToPreview: (Uri, MediaTypeToSend) -> Unit,
    onGoToGallery: () -> Unit,
    onGoToTakePhoto: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    currentPost: Int = 0,
    postsViewModel: PostsViewModel = hiltViewModel(),
    mediaInputViewModel: MediaInputViewModel = hiltViewModel()
) {

    val scope = rememberCoroutineScope()


    val pagerState = rememberPagerState(
        initialPage = mainScreenPage.ordinal,
        pageCount = { 2 }
    )

    val flingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        snapPositionalThreshold = 0.125f
    )


    BackHandler(enabled = pagerState.currentPage != 0) {
        scope.launch {
            pagerState.animateScrollToPage(0)
        }
    }


    val posts by postsViewModel.shownPosts.collectAsStateWithLifecycle()
    val miState = mediaInputViewModel.state.collectAsStateWithLifecycle()
    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        VerticalPager(
            state = pagerState,
            flingBehavior = flingBehavior,
            userScrollEnabled = !miState.value.isRecording,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {

                0 -> Box(Modifier.fillMaxSize().padding(top = mainTopBarHeight())) {
                    MyMediaCreationRoot(onGoToPreview = onGoToPreview)
                }

                1 -> if (posts.isNotEmpty()) {
                    WatchPhotoScreenRouteForMain(
                        onGoToTakePhoto = {
                            scope.launch {
                                pagerState.animateScrollToPage(0)
                            }
                        },
                        onGoToGallery = onGoToGallery,
                        postIndex = currentPost.coerceIn(posts.indices),
                        postsViewModel = postsViewModel,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                } else {
                    NoPostsYet()
                }
            }
        }
    }


}
