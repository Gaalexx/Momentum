package com.project.momentum.presentation.friends.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.R
import com.project.momentum.domain.friends.model.FriendRequest
import com.project.momentum.domain.friends.model.User
import com.project.momentum.presentation.common.assets.AppButton
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.common.assets.FriendSearchField
import com.project.momentum.presentation.common.assets.ScreenTopBar
import com.project.momentum.presentation.common.theme.AuthScreenStyle
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews
import com.project.momentum.presentation.friends.ui.assets.AddFriendDialog
import com.project.momentum.presentation.friends.ui.assets.DeleteFriendDialog
import com.project.momentum.presentation.friends.ui.assets.FriendItem
import com.project.momentum.presentation.friends.ui.assets.FriendRequestCard
import com.project.momentum.presentation.friends.viewmodel.FriendsScreenEvent
import com.project.momentum.presentation.friends.viewmodel.FriendsScreenState
import com.project.momentum.presentation.friends.viewmodel.FriendsViewModel

@Composable
fun FriendsScreenRoute(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBackClick: () -> Unit,
    onFriendClick: (User) -> Unit,
    viewModel: FriendsViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    FriendsScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onBackClick = onBackClick,
        onFriendClick = onFriendClick,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
private fun FriendsScreen(
    uiState: FriendsScreenState,
    onEvent: (FriendsScreenEvent) -> Unit,
    onBackClick: () -> Unit,
    onFriendClick: (User) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) = AuthScreenStyle {
    val addFriend = { onEvent(FriendsScreenEvent.ShowAddFriendDialogEvent(true)) }
    val margin = dimensionResource(R.dimen.screen_horizontal_padding)
    val friends = uiState.visibleFriends
    val requests = uiState.visibleRequests

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding()
            .imePadding()
    ) {
        ScreenTopBar(
            title = R.string.friends_screen_headliner,
            onBackClick = onBackClick
        ) {
            CircleButton(
                onClick = addFriend,
                icon = Icons.Filled.PersonAdd,
                contentDescription = stringResource(R.string.friend_search),
                iconColor = MaterialTheme.colorScheme.primary,
            )
        }
        FriendSearchField(
            query = uiState.searchQuery,
            onQueryChange = { onEvent(FriendsScreenEvent.SearchQueryChange(it)) },
            modifier = Modifier.padding(start = margin, end = margin, top = 16.dp)
        )

        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            onRefresh = { onEvent(FriendsScreenEvent.RefreshPageEvent) },
            isRefreshing = uiState.isRefreshing
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = margin, end = margin, bottom = 24.dp),
                verticalArrangement = if (friends.isEmpty() && requests.isEmpty() && !uiState.isLoading) {
                    Arrangement.Center
                } else Arrangement.Top
            ) {
                if (uiState.isLoading) {
                    item { FriendsLoading() }
                    return@LazyColumn
                }

                if (requests.isNotEmpty()) {
                    item { FriendsHeading(stringResource(R.string.friend_requests), requests.size) }
                    items(
                        items = requests,
                        key = { "request-${it.id}" }
                    ) { request ->
                        FriendRequestCard(
                            request = request,
                            onEvent = onEvent,
                            modifier = Modifier
                                .animateItem()
                                .padding(bottom = 6.dp)
                        )
                    }
                }

                if (friends.isEmpty()) {
                    item {
                        EmptyFriends(
                            searching = uiState.isSearching,
                            onAddFriend = addFriend,
                            modifier = Modifier.padding(top = if (requests.isEmpty()) 0.dp else 24.dp)
                        )
                    }
                } else {
                    item {
                        if (!uiState.isSearching) {
                            FriendsHeading(stringResource(R.string.friends_screen_sub_headliner), friends.size)
                        } else {
                            FriendsHeading(stringResource(R.string.friends_search_results))
                        }
                    }
                    items(
                        items = friends,
                        key = { it.id }
                    ) { friend ->
                        FriendItem(
                            friend = friend,
                            onClick = { onFriendClick(friend) },
                            onRemove = {
                                onEvent(FriendsScreenEvent.ShowDeleteFriendDialogEvent(true, friend))
                            },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            modifier = Modifier
                                .animateItem()
                                .padding(bottom = 7.dp)
                        )
                    }
                }
            }
        }
    }

    if (uiState.showDeleteFriendDialog) {
        val dismiss = {
            onEvent(FriendsScreenEvent.ShowDeleteFriendDialogEvent(false, uiState.friendToDelete))
        }
        DeleteFriendDialog(
            friend = uiState.friendToDelete,
            onAccept = {
                onEvent(FriendsScreenEvent.DeleteFriendEvent)
                dismiss()
            },
            onDismiss = dismiss
        )
    }

    if (uiState.showAddFriendDialog) {
        AddFriendDialog(
            value = uiState.addFriendQuery,
            selectedIndex = uiState.selectedIndex,
            onEvent = onEvent,
            errorText = uiState.errorText?.takeIf { uiState.errorState }?.let { stringResource(it) }
        )
    }
}

@Composable
private fun FriendsHeading(title: String, count: Int? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (count == null) 35.dp else 27.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            fontSize = 21.sp,
            lineHeight = 28.sp,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (count != null) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(min = 30.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun EmptyFriends(
    searching: Boolean,
    onAddFriend: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (searching) Icons.Outlined.Search else Icons.Outlined.Group,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                .padding(18.dp)
                .size(30.dp)
        )
        Spacer(Modifier.height(25.dp))
        Text(
            text = stringResource(
                if (searching) R.string.friends_screen_search_nothing else R.string.friends_screen_no_friends
            ),
            style = MaterialTheme.typography.titleLarge,
            fontSize = 24.sp,
            lineHeight = 35.sp,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(
                if (searching) R.string.friends_screen_search_support_mess
                else R.string.friends_screen_no_friends_support_mess
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (!searching) {
            Spacer(Modifier.height(40.dp))
            AppButton(
                text = stringResource(R.string.friend_search),
                onClick = onAddFriend,
                textStyle = MaterialTheme.typography.labelLarge,
                shape = MaterialTheme.shapes.large,
                maxLines = Int.MAX_VALUE,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .heightIn(min = 48.dp)
            )
        }
    }
}

@Composable
private fun FriendsLoading() {
    val color = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier = Modifier.padding(top = 32.dp)) {
        Text(
            text = stringResource(R.string.friends_screen_search_loading),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        repeat(3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.size(44.dp).background(color, CircleShape))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Spacer(Modifier.fillMaxWidth(0.55f).height(12.dp).background(color, CircleShape))
                    Spacer(Modifier.fillMaxWidth(0.85f).height(8.dp).background(color, CircleShape))
                }
            }
        }
    }
}

@PhonePreviews
@Composable
private fun FriendsScreenPreview() = MomentumTheme {
    FriendsScreen(
        uiState = FriendsScreenState(
            friends = listOf(
                User("1", "Мирослав", "", description = "Люблю горы, кофе и хорошие книги."),
                User("2", "Мария", "", description = "Собираю плейлисты и бегаю по утрам."),
                User("3", "Никита", ""),
                User("4", "Ольга", "", description = "Учу языки и рисую скетчи")
            ),
            friendRequests = listOf(
                FriendRequest("1", "5", "Никита"),
                FriendRequest("2", "6", "Ольга")
            )
        ),
        onBackClick = {},
        onFriendClick = {},
        onEvent = {}
    )
}
