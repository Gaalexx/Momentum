package com.project.momentum.presentation.account.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.R
import com.project.momentum.domain.posts.model.PostData
import com.project.momentum.presentation.account.viewmodel.AccountInfoEvent
import com.project.momentum.presentation.account.viewmodel.AccountInfoState
import com.project.momentum.presentation.account.viewmodel.AccountInfoViewModel
import com.project.momentum.presentation.common.assets.AppButton
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.common.assets.DialogInfo
import com.project.momentum.presentation.common.assets.PostGridLayout
import com.project.momentum.presentation.common.assets.ProfileIdentity
import com.project.momentum.presentation.common.assets.ProfileTopBar
import com.project.momentum.presentation.common.assets.S3PhotoGrid
import com.project.momentum.presentation.common.theme.AuthScreenStyle
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.contentcreation.models.MediaTypeToSend
import com.project.momentum.presentation.posts.ui.postDialogInfo
import com.project.momentum.presentation.posts.viewmodel.GalleryEvent
import com.project.momentum.presentation.posts.viewmodel.PostGridSection
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel

data class AddButtonActions(
    val onGoToCamera: () -> Unit = {},
    val onImportPostFromVk: () -> Unit = {},
    val onImportPostFromDevice: () -> Unit = {}
)

@Composable
fun AccountRoot(
    onBackClick: () -> Unit,
    onGoToPreview: (Uri, MediaTypeToSend) -> Unit,
    onGoToCamera: () -> Unit,
    onPostClick: (Int, String) -> Unit,
    onEditClick: (AccountInfoState) -> Unit,
    modifier: Modifier = Modifier,
    postsViewModel: PostsViewModel = hiltViewModel(),
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    accountInfoViewModel: AccountInfoViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        accountInfoViewModel.onEvent(AccountInfoEvent.GetInfo)
    }
    val context = LocalContext.current

    val mediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            return@rememberLauncherForActivityResult
        }
        val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
        val mediaType = when (mimeType) {
            "image/jpeg" -> MediaTypeToSend.PHOTO
            "video/mp4" -> MediaTypeToSend.VIDEO
            else -> MediaTypeToSend.PHOTO
        }
        onGoToPreview(uri, mediaType)
    }

    val uiInfoState by accountInfoViewModel.state.collectAsStateWithLifecycle()
    val uiState by postsViewModel.state.collectAsStateWithLifecycle()
    val posts by remember(postsViewModel, uiInfoState.userId) {
        postsViewModel.getUserPostsFlow(uiInfoState.userId)
    }.collectAsStateWithLifecycle()
    val onEvent = postsViewModel::onEvent
    val showActions = { show: Boolean ->
        accountInfoViewModel.onEvent(AccountInfoEvent.OnShowActionsDialog(show))
    }

    AccountScreen(
        uiInfoState = uiInfoState,
        posts = posts,
        modifier = modifier,
        onBackClick = onBackClick,
        addButtonActions = AddButtonActions(
            onGoToCamera = {
                showActions(false)
                onGoToCamera()
            },
            onImportPostFromVk = {
                showActions(false)
            },
            onImportPostFromDevice = {
                showActions(false)
                mediaLauncher.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageAndVideo
                    )
                )
            }
        ),
        onAddPostClick = { showActions(!uiInfoState.isShowingActionsDialog) },
        onPostClick = { index -> onPostClick(index, uiInfoState.userId) },
        onLongPostClick = { onEvent(GalleryEvent.SelectPost(it)) },
        postDialogInfo = uiState.postDialogInfo(onEvent),
        onEditClick = { onEditClick(uiInfoState) },
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
fun AccountScreen(
    uiInfoState: AccountInfoState,
    posts: List<PostData>,
    onPostClick: (Int) -> Unit,
    onLongPostClick: (String?) -> Unit,
    postDialogInfo: DialogInfo.PostDialogInfo,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    addButtonActions: AddButtonActions? = null,
    onAddPostClick: (() -> Unit)? = null,
    onEditClick: (() -> Unit)? = null,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) = AuthScreenStyle {
    val myProfile = onEditClick != null
    if (uiInfoState.isShowingActionsDialog && onAddPostClick != null && addButtonActions != null) {
        ImportPostDialog(
            addButtonActions = addButtonActions,
            onDismiss = onAddPostClick
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding()
    ) {
        ProfileTopBar(
            title = if (myProfile) R.string.account_title else R.string.friend_profile_title,
            onBackClick = onBackClick
        ) {
            if (onEditClick != null) {
                CircleButton(
                    onClick = onEditClick,
                    icon = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.button_edit),
                    size = 44.dp,
                    iconSize = 22.dp,
                    iconColor = MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 0.dp
                )
            }
        }

        S3PhotoGrid(
            sections = listOf(PostGridSection(posts)),
            onPostClick = onPostClick,
            onLongPostClick = onLongPostClick,
            postDialogInfo = postDialogInfo,
            layout = PostGridLayout.Profile,
            modifier = Modifier.fillMaxSize(),
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileIdentity(
                    id = uiInfoState.userId,
                    name = uiInfoState.name,
                    avatarUrl = uiInfoState.profilePhotoURL,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    large = true
                ) { avatar, userName ->
                    avatar()
                    Spacer(Modifier.height(17.dp))
                    userName()
                }
                Spacer(Modifier.height(42.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.account_my_publications),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 23.sp,
                        lineHeight = 34.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (onAddPostClick != null && posts.isNotEmpty()) {
                        CircleButton(
                            onClick = onAddPostClick,
                            icon = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.add_publication),
                            size = 44.dp,
                            iconSize = 22.dp,
                            iconColor = MaterialTheme.colorScheme.primary,
                            shadowElevation = 0.dp
                        )
                    }
                }
                if (posts.isEmpty()) {
                    Spacer(Modifier.height(22.dp))
                    EmptyAlbum(onAddPostClick = onAddPostClick)
                }
            }
        }
    }
}

@Composable
private fun EmptyAlbum(onAddPostClick: (() -> Unit)?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.large)
            .padding(horizontal = 12.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = stringResource(R.string.account_empty),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        if (onAddPostClick != null) {
            AppButton(
                text = stringResource(R.string.add_publication),
                onClick = onAddPostClick,
                textStyle = MaterialTheme.typography.labelLarge,
                shape = MaterialTheme.shapes.large,
                maxLines = 2,
                modifier = Modifier
                    .widthIn(min = 236.dp)
                    .heightIn(min = 48.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AccountScreenPreview() = MomentumTheme {
    AccountScreen(
        uiInfoState = AccountInfoState(userId = "52", name = "PreviewName", email = ""),
        posts = emptyList(),
        onPostClick = {},
        onLongPostClick = {},
        postDialogInfo = DialogInfo.PostDialogInfo(),
        onEditClick = {},
        onBackClick = {},
        onAddPostClick = {}
    )
}
