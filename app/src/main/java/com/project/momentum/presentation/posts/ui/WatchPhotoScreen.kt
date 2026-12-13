package com.project.momentum.presentation.posts.ui

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.project.momentum.R
import com.project.momentum.domain.media.model.MediaType
import com.project.momentum.domain.posts.model.PostData
import com.project.momentum.domain.posts.model.ReactionData
import com.project.momentum.domain.posts.model.ReactionType
import com.project.momentum.presentation.common.assets.AudioView
import com.project.momentum.presentation.common.assets.DialogInfo
import com.project.momentum.presentation.common.assets.MainTopBar
import com.project.momentum.presentation.common.assets.VideoView
import com.project.momentum.presentation.common.assets.mainTopBarHeight
import com.project.momentum.presentation.common.common.LoadingOverlay
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.posts.reactions.PostDialogContent
import com.project.momentum.presentation.posts.reactions.ReactionsDialog
import com.project.momentum.presentation.posts.reactions.ReactionsRow
import com.project.momentum.presentation.posts.reactions.ShowDialogContent
import com.project.momentum.presentation.posts.viewmodel.GalleryEvent
import com.project.momentum.presentation.posts.viewmodel.PostsState
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel
import com.project.momentum.presentation.posts.viewmodel.WatchPhotoEvent
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun WatchPhotoScreenRoute(
    onGoToTakePhoto: () -> Unit,
    onGoToGallery: () -> Unit,
    postIndex: Int,
    userId: String? = null,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    postsViewModel: PostsViewModel = hiltViewModel()
) {

    val uiState by postsViewModel.state.collectAsStateWithLifecycle()

    val userPosts by remember(userId) {
        if (userId != null) {
            postsViewModel.getUserPostsFlow(userId)
        } else {
            MutableStateFlow(null)
        }
    }.collectAsStateWithLifecycle()
    val posts = if (userId == null) uiState.posts else (userPosts ?: listOf())

    WatchPhotoScreenFull(
        onGoToTakePhoto = onGoToTakePhoto,
        onGoToGallery = onGoToGallery,

        postDialogInfo = DialogInfo.PostDialogInfo(
            onHidePost = {
                postsViewModel.onEvent(
                    GalleryEvent.OnHidePost(
                        uiState.selectedPost
                            ?: throw Exception("GalleryScreenContent:OnHidePost: Selected post is null")
                    )
                )
                postsViewModel.onEvent(GalleryEvent.OnShowActionsDialog(!uiState.isShowingActionsDialog))
                postsViewModel.onEvent(GalleryEvent.SelectPost(null))
            },
            onDeletePost = {
                postsViewModel.onEvent(
                    GalleryEvent.OnDeletePost(
                        uiState.selectedPost
                            ?: throw Exception("GalleryScreenContent:OnDeletePost: Selected post is null")
                    )
                )
                postsViewModel.onEvent(GalleryEvent.OnShowActionsDialog(!uiState.isShowingActionsDialog))
                postsViewModel.onEvent(GalleryEvent.SelectPost(null))
            },
            isShowingActionsDialog = uiState.isShowingActionsDialog,
            selectedPost = uiState.selectedPost
        ),

        onShowReactionDialog = { postId ->
            postsViewModel.onEvent(GalleryEvent.SelectPost(postId))
            postsViewModel.onWatchPhotoEvent(
                WatchPhotoEvent.OnShowReactionDialogEvent(postId != null)
            )
        },
        onReactionClick = { postId, reaction ->
            postsViewModel.onWatchPhotoEvent(
                WatchPhotoEvent.OnReactionClick(postId, reaction)
            )
        },
        onTranscript = { postId ->
            postsViewModel.onEvent(GalleryEvent.GetSpeechTranscription(postId))
        },
        onPostSelect = { postId ->
            postsViewModel.onEvent(GalleryEvent.SelectPost(postId))
        },
        postIndex = postIndex,
        posts = posts,
        uiState = uiState,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
fun WatchPhotoScreenFull(
    onGoToTakePhoto: () -> Unit,
    onGoToGallery: () -> Unit,
    onTranscript: (String) -> Unit,
    onPostSelect: (String) -> Unit,
    postDialogInfo: DialogInfo,
    onShowReactionDialog: (String?) -> Unit,
    onReactionClick: (String, ReactionType) -> Unit,
    postIndex: Int,
    uiState: PostsState,
    posts: List<PostData>,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {

    Surface(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.systemBars)
            .background(MaterialTheme.colorScheme.surface)
            .fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        WatchPhotoScreen(
            onShowReactionDialog = onShowReactionDialog,
            onReactionClick = onReactionClick,
            onGoToTakePhoto = onGoToTakePhoto,
            onGoToGallery = onGoToGallery,
            onTranscript = onTranscript,
            postDialogInfo = postDialogInfo,
            postIndex = postIndex,
            posts = posts,
            currentUserId = uiState.currentUserId,
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            onPostSelect = onPostSelect
        )
    }
}


@Composable
fun WatchPhotoScreenRouteForMain(
    onGoToTakePhoto: () -> Unit,
    onGoToGallery: () -> Unit,
    postIndex: Int,
    userId: String? = null,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    postsViewModel: PostsViewModel = hiltViewModel()
) {

    val uiState by postsViewModel.state.collectAsStateWithLifecycle()

    val posts by remember(postsViewModel) { postsViewModel.getShownPostsFlow() }.collectAsStateWithLifecycle()

    WatchPhotoScreen(
        onShowReactionDialog = { postId ->
            postsViewModel.onWatchPhotoEvent(
                WatchPhotoEvent.OnShowReactionDialogEvent(postId != null)
            )
            postsViewModel.onEvent(GalleryEvent.SelectPost(postId))
        },
        onReactionClick = { postId, reaction ->
            postsViewModel.onWatchPhotoEvent(
                WatchPhotoEvent.OnReactionClick(postId, reaction)
            )
        },
        onGoToTakePhoto = onGoToTakePhoto,
        onGoToGallery = onGoToGallery,
        postDialogInfo = DialogInfo.PostDialogInfo(
            onHidePost = {
                postsViewModel.onEvent(
                    GalleryEvent.OnHidePost(
                        uiState.selectedPost
                            ?: throw Exception("GalleryScreenContent:OnHidePost: Selected post is null")
                    )
                )
                postsViewModel.onEvent(GalleryEvent.OnShowActionsDialog(!uiState.isShowingActionsDialog))
                postsViewModel.onEvent(GalleryEvent.SelectPost(null))
            },
            onDeletePost = {
                postsViewModel.onEvent(
                    GalleryEvent.OnDeletePost(
                        uiState.selectedPost
                            ?: throw Exception("GalleryScreenContent:OnDeletePost: Selected post is null")
                    )
                )
                postsViewModel.onEvent(GalleryEvent.OnShowActionsDialog(!uiState.isShowingActionsDialog))
                postsViewModel.onEvent(GalleryEvent.SelectPost(null))
            },
            isShowingActionsDialog = uiState.isShowingActionsDialog,
            selectedPost = uiState.selectedPost
        ),
        onTranscript = { postId ->
            postsViewModel.onEvent(GalleryEvent.GetSpeechTranscription(postId))
        },
        onPostSelect = { postId ->
            postsViewModel.onEvent(GalleryEvent.SelectPost(postId))
        },
        postIndex = postIndex,
        posts = posts,
        currentUserId = uiState.currentUserId,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
fun WatchPhotoScreen(
    onShowReactionDialog: (String?) -> Unit,
    onReactionClick: (String, ReactionType) -> Unit,
    onGoToTakePhoto: () -> Unit,
    onGoToGallery: () -> Unit,
    onPostSelect: (String) -> Unit,
    postDialogInfo: DialogInfo,
    onTranscript: (String) -> Unit,
    postIndex: Int,
    currentUserId: String,
    posts: List<PostData>,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    if (posts.isEmpty()) {
        LoadingOverlay()
        return
    }

    val pagerState =
        rememberPagerState(initialPage = postIndex.coerceIn(posts.indices)) { posts.size }
    val currentPost = posts[pagerState.currentPage.coerceIn(posts.indices)]
    var isSeeking by remember(currentPost.id) { mutableStateOf(false) }
    var showTranscript by remember(currentPost.id) { mutableStateOf(false) }
    val finishSeeking = {
        showTranscript = false
        isSeeking = false
    }
    BackHandler(enabled = isSeeking && !postDialogInfo.isShowingActionsDialog) {
        if (showTranscript) showTranscript = false else finishSeeking()
    }
    LaunchedEffect(currentPost.id) { onPostSelect(currentPost.id) }

    val dismissSeek = if (isSeeking) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = finishSeeking,
        )
    } else Modifier
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .then(dismissSeek)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.surface,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                PostBottomBar(
                    onGoToGallery = onGoToGallery,
                    onReply = onGoToTakePhoto,
                    onMore = { onShowReactionDialog(currentPost.id) },
                    enabled = !isSeeking,
                    modifier = Modifier.blur(if (isSeeking) 18.dp else 0.dp),
                )
            },
        ) { padding ->
            val topBarHeight = mainTopBarHeight()
            val bottomBarHeight = padding.calculateBottomPadding()
            VerticalPager(
                state = pagerState,
                key = { posts[it].id },
                userScrollEnabled = !isSeeking,
                modifier = Modifier.fillMaxSize(),
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapPositionalThreshold = 0.15f
                )
            ) { page ->
                val post = posts[page]
                val isCurrentPage = page == pagerState.currentPage
                val seekingThisPost = isSeeking && isCurrentPage
                val pageSemantics =
                    if (isCurrentPage) Modifier else Modifier.clearAndSetSemantics {}
                val transition =
                    if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                        with(sharedTransitionScope) {
                            Modifier.sharedElement(
                                sharedContentState = rememberSharedContentState(key = "person-post-${post.id}"),
                                animatedVisibilityScope = animatedVisibilityScope,
                                boundsTransform = { _, _ -> tween(750) },
                            )
                        }
                    } else Modifier

                BoxWithConstraints(
                    Modifier
                        .fillMaxSize()
                        .then(pageSemantics),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentHeight = maxHeight - topBarHeight - bottomBarHeight
                    val compact = contentHeight < 420.dp
                    val sectionGap = if (compact) 10.dp else 22.dp
                    val authorBottom = if (compact) 10.dp else 18.dp
                    val captionGap = if (compact) 6.dp else 12.dp
                    val captionHeight =
                        if (post.title.isBlank()) 0.dp else with(LocalDensity.current) {
                            26.sp.toDp() + captionGap
                        }
                    val authorHeight =
                        with(LocalDensity.current) { maxOf(44.dp, 38.sp.toDp() + 2.dp) }
                    val detailsHeight =
                        sectionGap * 2 + authorHeight + authorBottom + captionHeight + 48.dp + 8.dp
                    val mediaSize = (contentHeight - detailsHeight).coerceAtLeast(128.dp)
                    val cardWidth = minOf(maxWidth, mediaSize + 24.dp)
                    Column(
                        Modifier
                            .width(cardWidth)
                            .verticalScroll(rememberScrollState(), enabled = !seekingThisPost)
                            .padding(
                                start = 12.dp,
                                end = 12.dp,
                                top = topBarHeight,
                                bottom = bottomBarHeight
                            ),
                    ) {
                        PostAuthor(
                            post = post,
                            modifier = Modifier.padding(
                                start = 10.dp,
                                end = 10.dp,
                                top = sectionGap,
                                bottom = authorBottom
                            ),
                        )
                        PostMedia(
                            post = post,
                            modifier = transition
                                .fillMaxWidth()
                                .aspectRatio(1f),
                            isPlaying = isCurrentPage,
                            isSeeking = seekingThisPost,
                            onTap = { onShowReactionDialog(post.id) },
                            onLongPress = {
                                isSeeking = !isSeeking
                                showTranscript = false
                            },
                            onTranscript = {
                                showTranscript = true
                                onTranscript(post.id)
                            },
                        )
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .blur(if (seekingThisPost) 18.dp else 0.dp)
                                .padding(
                                    start = 10.dp,
                                    end = 10.dp,
                                    top = sectionGap,
                                    bottom = 8.dp
                                ),
                        ) {
                            if (post.title.isNotBlank()) {
                                Text(
                                    text = post.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontSize = 20.sp,
                                    lineHeight = 26.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(captionGap))
                            }
                            ReactionsRow(
                                curUser = currentUserId,
                                reactionsData = post.reactions.orEmpty(),
                                onReactionClick = { reaction ->
                                    if (seekingThisPost) finishSeeking() else onReactionClick(
                                        post.id,
                                        reaction
                                    )
                                },
                                onAddReaction = {
                                    if (seekingThisPost) finishSeeking() else onShowReactionDialog(
                                        post.id
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
        if (showTranscript) {
            PostTranscription(
                text = currentPost.transcription,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.32f)
                    .padding(bottom = 16.dp),
            )
        }
    }
    if (postDialogInfo.isShowingActionsDialog) {
        Dialog(onDismissRequest = { onShowReactionDialog(null) }) {
            ReactionsDialog(
                onReactionClick = { reaction ->
                    onReactionClick(currentPost.id, reaction)
                    onShowReactionDialog(null)
                }
            ) {
                when (postDialogInfo) {
                    is DialogInfo.PostDialogInfo -> PostDialogContent(
                        isOwner = currentPost.isOwner,
                        onHidePost = postDialogInfo.onHidePost,
                        onDeletePost = postDialogInfo.onDeletePost,
                    )

                    is DialogInfo.Hidden -> ShowDialogContent(onShowPost = postDialogInfo.onShowPost)
                }
            }
        }
    }
}

@Composable
private fun PostAuthor(post: PostData, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val locale = LocalConfiguration.current.locales[0]
    val date = remember(locale, post.createdAt) {
        post.createdAtInstantOrNull()?.let { instant ->
            val pattern = DateFormat.getBestDateTimePattern(locale, "yMMMMd")
            DateTimeFormatter.ofPattern(pattern, locale).withZone(ZoneId.systemDefault())
                .format(instant)
        }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(lerp(colors.secondaryContainer, colors.primary, 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            val name = post.userName.trim()
            if (name.isEmpty()) {
                Icon(
                    Icons.Outlined.AccountCircle,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer
                )
            } else {
                Text(
                    text = name.substring(0, name.offsetByCodePoints(0, 1)).uppercase(locale),
                    color = colors.onPrimaryContainer,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            if (!post.avatarPresignedURL.isNullOrBlank()) {
                AsyncImage(
                    model = post.avatarPresignedURL,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = post.userName,
                color = colors.onSurface,
                style = MaterialTheme.typography.titleSmall,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (date != null) {
                Text(
                    text = date,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 18.sp,
                    letterSpacing = 0.sp,
                )
            }
        }
    }
}

@Composable
private fun PostMedia(
    post: PostData,
    modifier: Modifier,
    isPlaying: Boolean,
    isSeeking: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onTranscript: () -> Unit,
) {
    val context = LocalContext.current
    if (post.mediaType == MediaType.IMAGE) {
        AsyncImage(
            model = post.presignedURL,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(
                    onClickLabel = stringResource(R.string.post_add_reaction),
                    onClick = onTap
                ),
        )
        return
    }

    Box(modifier.combinedClickable(onClick = onTap, onLongClick = onLongPress)) {
        if (post.mediaType == MediaType.VIDEO) {
            VideoView(context, post.presignedURL, isEditable = isSeeking, isPlaying = isPlaying)
        } else {
            AudioView(context, post.presignedURL, isEditable = isSeeking, isPlaying = isPlaying)
        }
        if (isSeeking) {
            IconButton(
                onClick = onTranscript,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp)
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Default.TextFields,
                    contentDescription = stringResource(R.string.transcription),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun PostTranscription(text: String?, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(R.string.transcription),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(8.dp))
            if (text == null) {
                LoadingOverlay()
            } else {
                Text(
                    text = text,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Preview(locale = "ru", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun WatchPhotoScreenPreview() {
    val post = PostData(
        id = "1",
        userId = "maria",
        userName = "Мария",
        title = "Кофе с утра",
        presignedURL = "",
        mediaType = MediaType.IMAGE,
        isOwner = false,
        createdAt = "2026-03-12T14:38:50Z",
        reactions = listOf(
            ReactionData(ReactionType.HEART, listOf("1")),
            ReactionData(ReactionType.CLOWN, listOf("2", "3", "4")),
        ),
    )
    MomentumTheme {
        Box(Modifier.fillMaxSize()) {
            WatchPhotoScreenFull(
                onGoToTakePhoto = {},
                onGoToGallery = {},
                onTranscript = {},
                onPostSelect = {},
                postDialogInfo = DialogInfo.PostDialogInfo(),
                onShowReactionDialog = {},
                onReactionClick = { _, _ -> },
                postIndex = 0,
                posts = listOf(post),
                uiState = PostsState(
                    posts = listOf(post),
                    hiddenPosts = emptyList(),
                    isRefreshing = false,
                    currentUserId = "me"
                ),
            )
            MainTopBar(
                onProfileClick = {},
                onGoToFriends = {},
                onGoToSettings = {},
                modifier = Modifier.statusBarsPadding(),
            )
        }
    }
}
