package com.project.momentum.presentation.friends.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.R
import com.project.momentum.presentation.friends.viewmodel.FriendsScreenEvent
import com.project.momentum.presentation.friends.viewmodel.FriendsViewModel
import com.project.momentum.presentation.common.assets.BackCircleButton
import com.project.momentum.presentation.common.assets.FriendSearchField
import com.project.momentum.presentation.common.assets.AddFriendCircleButton
import com.project.momentum.presentation.friends.ui.assets.AddFriendDialog
import com.project.momentum.presentation.friends.ui.assets.DeleteFriendDialog
import com.project.momentum.presentation.friends.ui.assets.FriendRequestCarousel
import com.project.momentum.presentation.friends.viewmodel.FriendsScreenState
import kotlinx.coroutines.launch
import com.project.momentum.domain.friends.model.User
import com.project.momentum.domain.friends.model.FriendRequest
import kotlin.math.roundToInt


@Composable
fun FriendsScreenRoute(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBackClick: () -> Unit,
    onFriendClick: (User) -> Unit,
    viewModel: FriendsViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val addFriend: () -> Unit =
        { viewModel.onEvent(FriendsScreenEvent.ShowAddFriendDialogEvent(true)) }
    val onEvent = viewModel::onEvent
    val errorState = uiState.errorState
    val errorTextId = uiState.errorText

    FriendsScreen(
        onBackClick,
        onFriendClick,
        uiState,
        addFriend,
        onEvent,
        errorState,
        errorTextId,
        sharedTransitionScope,
        animatedVisibilityScope
    )

}

@Composable
fun FriendsScreen(
    onBackClick: () -> Unit,
    onFriendClick: (User) -> Unit,
    uiState: FriendsScreenState,
    addFriend: () -> Unit,
    onEvent: (FriendsScreenEvent) -> Unit,
    errorState: Boolean = false,
    errorTextId: Int?,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    val bg = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface


    val userFriends = uiState.friends
    val isLoading = uiState.isLoading
    val showAddFriendDialog = uiState.showAddFriendDialog
    val showDeleteFriendDialog = uiState.showDeleteFriendDialog
    val addFriendQuery = uiState.addFriendQuery
    val searchQuery = uiState.searchQuery
    val selectedIndex = uiState.selectedIndex


    val filteredFriends = remember(userFriends, searchQuery) {
        if (searchQuery.isEmpty()) {
            userFriends
        } else {
            userFriends.filter { friend ->
                friend.name.contains(searchQuery, ignoreCase = true) ||
                        (friend.description?.contains(searchQuery, ignoreCase = true) == true)
            }
        }
    }

    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(
                vertical = if (isPortrait) 14.dp else 8.dp,
                horizontal = if (isPortrait) 0.dp else 8.dp
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isPortrait) 14.dp else 24.dp,
                    vertical = if (isPortrait) 10.dp else 16.dp
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                BackCircleButton(
                    onClick = onBackClick
                )
                Spacer(modifier = Modifier.weight(1f))
                AddFriendCircleButton(
                    onClick = { addFriend() }
                )

            }

            Text(
                text = stringResource(R.string.friends_screen_headliner),
                color = textColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(top = 15.dp)
                    .align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(if (isPortrait) 40.dp else 24.dp))

        FriendSearchField(
            query = searchQuery,
            onQueryChange = { onEvent(FriendsScreenEvent.SearchQueryChange(it)) },
            modifier = Modifier.padding(horizontal = 16.dp),
            onSearch = { /* Можно добавить логику поиска */ }
        )

        Spacer(modifier = Modifier.height(16.dp))

        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize(),
            onRefresh = { onEvent(FriendsScreenEvent.RefreshPageEvent) },
            isRefreshing = uiState.isRefreshing
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 3.dp
                            )
                            Text(
                                text = stringResource(R.string.friends_screen_search_loading),
                                color = textColor,
                                style = AppTextStyles.MainText
                            )
                        }
                    }
                } else {

                    if (uiState.friendRequests.isNotEmpty()) {


                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = if (isPortrait) 28.dp else 32.dp,
                                    vertical = 8.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.friend_requests),
                                color = textColor,
                                style = AppTextStyles.Headlines,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.friendRequests.size.toString(),
                                color = MaterialTheme.colorScheme.primary,
                                style = AppTextStyles.Headlines,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        FriendRequestCarousel(
                            uiState.friendRequests,
                            onEvent
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (isPortrait) 28.dp else 32.dp,
                                vertical = 8.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.friends_screen_sub_headliner),
                            color = textColor,
                            style = AppTextStyles.Headlines,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = userFriends.size.toString(),
                            color = MaterialTheme.colorScheme.primary,
                            style = AppTextStyles.Headlines,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (filteredFriends.isEmpty()) {
                        if (searchQuery.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f)
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "😕",
                                    fontSize = 48.sp,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.friends_screen_search_nothing),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = stringResource(R.string.friends_screen_search_support_mess),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f)
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "👥",
                                    fontSize = 48.sp,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.friends_screen_no_friends),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = stringResource(R.string.friends_screen_no_friends_support_mess),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(
                                    horizontal = if (isPortrait) 16.dp else 24.dp,
                                    vertical = 8.dp
                                ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = filteredFriends,
                                key = { it.id }
                            ) { friend ->
                                FriendItem(
                                    modifier = Modifier.animateItem(),
                                    friend = friend,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    onFriendClick = onFriendClick,
                                    onItemSwipe = {
                                        onEvent(
                                            FriendsScreenEvent.ShowDeleteFriendDialogEvent(
                                                true,
                                                friend
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

        }
    }
    if (showDeleteFriendDialog) {
        Dialog(
            onDismissRequest = {
                onEvent(
                    FriendsScreenEvent.ShowDeleteFriendDialogEvent(
                        false,
                        uiState.friendToDelete
                    )
                )
            }
        ) {
            DeleteFriendDialog(
                friendToDelete = uiState.friendToDelete,
                onAccept = {
                    onEvent(
                        FriendsScreenEvent.DeleteFriendEvent
                    )
                    onEvent(
                        FriendsScreenEvent.ShowDeleteFriendDialogEvent(
                            false,
                            uiState.friendToDelete
                        )
                    )
                },
                onDismiss = {
                    onEvent(
                        FriendsScreenEvent.ShowDeleteFriendDialogEvent(
                            false,
                            uiState.friendToDelete
                        )
                    )
                }
            )
        }
    }

    if (showAddFriendDialog) {
        Dialog(
            onDismissRequest = { onEvent(FriendsScreenEvent.ShowAddFriendDialogEvent(false)) }
        ) {
            AddFriendDialog(
                value = addFriendQuery,
                selectedIndex = selectedIndex,
                onEvent = onEvent,
                onValueChange = { onEvent(FriendsScreenEvent.AddFriendQueryChange(it)) },
                isError = errorState,
                errorText = if (errorTextId != null && errorState) stringResource(errorTextId) else ""
            )
        }
    }
}


@Composable
fun FriendButton(
    modifier: Modifier = Modifier,
    friend: User,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {

    val avatarModifier = if (
        sharedTransitionScope != null && animatedVisibilityScope != null
    ) {
        with(sharedTransitionScope) {
            modifier.sharedElement(
                sharedContentState = rememberSharedContentState(
                    key = "person-avatar-${friend.id}"
                ),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ ->
                    tween(750)
                }
            )
        }
    } else {
        modifier
    }

    Box(
        modifier = avatarModifier
            .aspectRatio(1.0f)
            .clip(CircleShape)
            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
    ) {
        if (friend.avatarUrl.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Outlined.AccountCircle,
                contentDescription = stringResource(R.string.account_avatar),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            )
        } else {
            AsyncImage(
                model = friend.avatarUrl,
                contentDescription = stringResource(R.string.account_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .clip(CircleShape)
            )
        }

    }
}


@Composable
fun FriendItem(
    modifier: Modifier = Modifier,
    friend: User,
    onFriendClick: (User) -> Unit,
    onFriendLongTap: () -> Unit = {},
    onItemSwipe: () -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {

    val swipeState = rememberSwipeToDismissBoxState()
    val scope = rememberCoroutineScope()



    SwipeToDismissBox(
        state = swipeState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        color = MaterialTheme.colorScheme.error,
                        shape = RoundedCornerShape(15.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    tint = MaterialTheme.colorScheme.onError
                )
            }
        },
        enableDismissFromStartToEnd = false,
        onDismiss = { it ->
            if (it == SwipeToDismissBoxValue.EndToStart) {
                onItemSwipe()
                scope.launch {
                    swipeState.reset()
                }
            }
        }
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .combinedClickable(
                    onClick = { onFriendClick(friend) },
                    onLongClick = { onFriendLongTap() }
                )
        ) {
            Box(
                modifier = Modifier.padding(end = 12.dp)
            ) {
                FriendButton(
                    friend = friend,
                    modifier = Modifier
                        .width(67.dp)
                        .height(67.dp)
                        .padding(3.dp),
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                )

                if (friend.isOnline) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape
                            )
                    )
                }
            }
            if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                with(sharedTransitionScope) {
                    if (friend.description != null) {

                        Column {
                            Text(
                                modifier = Modifier.sharedBounds(
                                    sharedContentState = rememberSharedContentState(
                                        key = "person-name-${friend.id}"
                                    ),
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                                    boundsTransform = { _, _ ->
                                        tween(750)
                                    }
                                ),
                                text = friend.name,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = AppTextStyles.MainText
                            )
                            if (friend.description.isNotEmpty()) {
                                Text(
                                    friend.description,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = AppTextStyles.SupportingText
                                )
                            }
                        }
                    } else {
                        Text(
                            modifier = Modifier.sharedBounds(
                                sharedContentState = rememberSharedContentState(
                                    key = "person-name-${friend.id}"
                                ),
                                animatedVisibilityScope = animatedVisibilityScope,
                                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                                boundsTransform = { _, _ ->
                                    tween(750)
                                }
                            ),
                            text = friend.name,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = AppTextStyles.MainText
                        )
                    }
                }
            } else {
                if (friend.description != null) {
                    Column {
                        Text(
                            modifier = Modifier,
                            text = friend.name,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = AppTextStyles.MainText
                        )
                        if (friend.description.isNotEmpty()) {
                            Text(
                                friend.description,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = AppTextStyles.SupportingText
                            )
                        }
                    }
                } else {
                    Text(
                        modifier = Modifier,
                        text = friend.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = AppTextStyles.MainText
                    )
                }
            }

        }

    }


}

@Preview(
    name = "Friend Item",
    showBackground = true
)
@Composable
fun FriendsScreenPreview() = MomentumTheme {
    FriendsScreen(
        {},
        {},
        FriendsScreenState(
            friends = listOf(User("123", "User 1", "email1"), User("321", "User 2", "email2")),
            friendRequests = listOf(
                FriendRequest("312", "132", "User 3"),
                FriendRequest("313", "134", "User 4"),
                FriendRequest("22", "2322", "User 5")
            )
        ),
        {}, {},
        errorState = false, errorTextId = null
    )
}


@Preview(
    name = "Friend Item",
    showBackground = true
)
@Composable
fun FriendItemPreview() {
    MomentumTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
        ) {
            FriendItem(
                friend = User(
                    id = "preview1",
                    name = "Тестовый Друг",
                    email = "test.email",
                    avatarUrl = null,
                    isOnline = true,
                ),
                onFriendClick = {}
            )

            Spacer(modifier = Modifier.height(16.dp))

            FriendItem(
                friend = User(
                    id = "preview2",
                    name = "Друг со статусом",
                    email = "test.email.2",
                    avatarUrl = null,
                    description = "С описанием"
                ),
                onFriendClick = {}
            )
        }
    }
}
