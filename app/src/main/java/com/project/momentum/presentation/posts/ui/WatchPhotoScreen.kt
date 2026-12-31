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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.project.momentum.R
import com.project.momentum.domain.media.model.MediaType
import com.project.momentum.domain.posts.model.PostData
import com.project.momentum.domain.posts.model.ReactionData
import com.project.momentum.domain.posts.model.ReactionType
import com.project.momentum.presentation.common.assets.DialogInfo
import com.project.momentum.presentation.common.assets.MainTopBar
import com.project.momentum.presentation.common.assets.PostPlayer
import com.project.momentum.presentation.common.assets.mainTopBarHeight
import com.project.momentum.presentation.common.common.LoadingOverlay
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews
import com.project.momentum.presentation.posts.reactions.PostActionSheet
import com.project.momentum.presentation.posts.reactions.ReactionsRow
import com.project.momentum.presentation.posts.viewmodel.GalleryEvent
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel
import com.project.momentum.presentation.posts.viewmodel.WatchPhotoEvent
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WatchPhotoScreenRoute(
    onGoToTakePhoto: () -> Unit,
    onGoToGallery: () -> Unit,
    postIndex: Int,
    userId: String? = null,
    hidden: Boolean = false,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    postsViewModel: PostsViewModel = hiltViewModel()
) {

    val uiState by postsViewModel.state.collectAsStateWithLifecycle()

    val posts by remember(postsViewModel, userId, hidden) {
        when {
            hidden -> postsViewModel.hiddenPosts
            userId != null -> postsViewModel.getUserPostsFlow(userId)
            else -> postsViewModel.shownPosts
        }
    }.collectAsStateWithLifecycle()

    if (posts.isEmpty() && userId == null && !hidden) {
        NoPostsYet()
        return
    }

    val onEvent = postsViewModel::onEvent
    WatchPhotoScreen(
        onGoToTakePhoto = onGoToTakePhoto,
        onGoToGallery = onGoToGallery,
        postDialogInfo = if (hidden) uiState.hiddenDialogInfo(onEvent) else uiState.postDialogInfo(onEvent),
        onShowPostActions = { onEvent(GalleryEvent.SelectPost(it)) },
        onReactionClick = { postId, reaction ->
            postsViewModel.onWatchPhotoEvent(
                WatchPhotoEvent.OnReactionClick(postId, reaction)
            )
        },
        onTranscript = { postId ->
            onEvent(GalleryEvent.GetSpeechTranscription(postId))
        },
        postIndex = postIndex,
        posts = posts,
        currentUserId = uiState.currentUserId,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
private fun WatchPhotoScreen(
    onShowPostActions: (String?) -> Unit,
    onReactionClick: (String, ReactionType) -> Unit,
    onGoToTakePhoto: () -> Unit,
    onGoToGallery: () -> Unit,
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

    // Scaffold can recompose pager content after the page count has changed.
    val pagerPosts by rememberUpdatedState(posts)
    val pagerState =
        rememberPagerState(initialPage = postIndex.coerceIn(posts.indices)) { pagerPosts.size }
    val currentPost = posts[pagerState.currentPage.coerceIn(posts.indices)]
    var isSeeking by remember(currentPost.id) { mutableStateOf(false) }
    var showTranscript by remember(currentPost.id) { mutableStateOf(false) }
    val finishSeeking = {
        showTranscript = false
        isSeeking = false
    }
    BackHandler(enabled = isSeeking && postDialogInfo.selectedPost == null) {
        if (showTranscript) showTranscript = false else finishSeeking()
    }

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
            .windowInsetsPadding(WindowInsets.systemBars)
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
                    onMore = { onShowPostActions(currentPost.id) },
                    enabled = !isSeeking,
                    modifier = Modifier.blur(if (isSeeking) 18.dp else 0.dp),
                )
            },
        ) { padding ->
            val topBarHeight = mainTopBarHeight()
            val bottomBarHeight = padding.calculateBottomPadding()
            VerticalPager(
                state = pagerState,
                key = { index -> pagerPosts.getOrNull(index)?.id ?: index },
                userScrollEnabled = !isSeeking,
                modifier = Modifier.fillMaxSize(),
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapPositionalThreshold = 0.15f
                )
            ) { page ->
                val post = pagerPosts.getOrNull(page) ?: return@VerticalPager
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
                    modifier = pageSemantics.fillMaxSize()
                        .padding(top = topBarHeight, bottom = bottomBarHeight),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val mediaMaxSize = maxHeight * 0.65f
                    val gap = (maxHeight * 0.035f).coerceIn(8.dp, 22.dp)
                    Column(
                        modifier = Modifier.widthIn(max = dimensionResource(R.dimen.form_max_width))
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState(), enabled = !seekingThisPost)
                            .padding(horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PostAuthor(
                            post = post,
                            modifier = Modifier.padding(
                                start = 10.dp,
                                end = 10.dp,
                                top = gap,
                                bottom = gap
                            ),
                        )
                        PostMedia(
                            post = post,
                            modifier = transition
                                .widthIn(max = mediaMaxSize)
                                .fillMaxWidth()
                                .aspectRatio(1f),
                            isPlaying = isCurrentPage,
                            isSeeking = seekingThisPost,
                            onTap = { onShowPostActions(post.id) },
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
                                    top = gap,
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
                                Spacer(Modifier.height(gap / 2))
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
                                    if (seekingThisPost) finishSeeking() else onShowPostActions(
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

    postDialogInfo.selectedPost?.let { selectedPost ->
        PostActionSheet(
            post = selectedPost,
            currentUserId = currentUserId,
            info = postDialogInfo,
            onReactionClick = { reaction -> onReactionClick(selectedPost.id, reaction) },
            onDismiss = { onShowPostActions(null) }
        )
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
    if (post.mediaType == MediaType.IMAGE) {
        AsyncImage(
            model = post.presignedURL,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(8))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(
                    onClickLabel = stringResource(R.string.post_add_reaction),
                    onClick = onTap
                ),
        )
        return
    }

    Box(modifier.combinedClickable(onClick = onTap, onLongClick = onLongPress)) {
        PostPlayer(
            uri = post.presignedURL,
            audio = post.mediaType == MediaType.AUDIO,
            isEditable = isSeeking,
            isPlaying = isPlaying
        )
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

@PhonePreviews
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
            WatchPhotoScreen(
                onGoToTakePhoto = {},
                onGoToGallery = {},
                onTranscript = {},
                postDialogInfo = DialogInfo.PostDialogInfo(),
                onShowPostActions = {},
                onReactionClick = { _, _ -> },
                postIndex = 0,
                posts = listOf(post),
                currentUserId = "me",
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
