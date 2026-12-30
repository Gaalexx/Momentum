package com.project.momentum.presentation.cameracontentpager.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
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
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.presentation.common.assets.mainTopBarHeight
import com.project.momentum.presentation.contentcreation.models.ContentCreationMode
import com.project.momentum.presentation.contentcreation.ui.MediaCreationRoot
import com.project.momentum.presentation.contentcreation.viewmodel.CameraEvent
import com.project.momentum.presentation.contentcreation.viewmodel.MediaInputViewModel
import com.project.momentum.presentation.posts.ui.NoPostsYet
import com.project.momentum.presentation.posts.ui.WatchPhotoScreenRouteForMain
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

enum class MainScreenPage(val curPage: Int) {
    CONTENT_CREATION(0),
    MEDIA_VIEW(1)
}

@Composable
fun CameraContentPager(
    mainScreenPage: MainScreenPage = MainScreenPage.CONTENT_CREATION,
    initialMode: ContentCreationMode = ContentCreationMode.Camera,
    onGoToGallery: () -> Unit,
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
    var initialized by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(initialMode) {
        if (!initialized) {
            mediaInputViewModel.onEvent(CameraEvent.ChangeMode(initialMode))
            initialized = true
        }
    }
    val busy by remember(mediaInputViewModel) {
        mediaInputViewModel.state.map { it.busy }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = mediaInputViewModel.state.value.busy)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        VerticalPager(
            state = pagerState,
            flingBehavior = flingBehavior,
            userScrollEnabled = !busy,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {

                0 -> Box(Modifier.fillMaxSize().padding(top = mainTopBarHeight())) {
                    MediaCreationRoot(
                        viewModel = mediaInputViewModel,
                        postsViewModel = postsViewModel
                    )
                }

                1 -> if (posts.isNotEmpty()) {
                    WatchPhotoScreenRouteForMain(
                        onGoToTakePhoto = {
                            scope.launch {
                                pagerState.animateScrollToPage(0)
                            }
                        },
                        onGoToGallery = onGoToGallery,
                        postIndex = currentPost,
                        posts = posts,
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
