package com.project.momentum.presentation.friends.ui.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R
import com.project.momentum.domain.friends.model.FriendRequest
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.common.assets.ProfileAvatar
import com.project.momentum.presentation.friends.viewmodel.FriendsScreenEvent

@Composable
internal fun FriendRequestCard(
    request: FriendRequest,
    onEvent: (FriendsScreenEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isMomentum = colors.surface == colorResource(R.color.momentum_background)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceVariant, RoundedCornerShape(16.dp))
            .heightIn(min = 60.dp)
            .padding(start = 14.dp, end = 17.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileAvatar(
            name = request.userName,
            url = request.avatarUrl,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = request.userName,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurface,
            fontSize = 17.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(start = 6.dp)
        )
        CircleButton(
            onClick = { onEvent(FriendsScreenEvent.AcceptRequest(request)) },
            icon = Icons.Filled.Check,
            contentDescription = stringResource(R.string.accept_friend_request, request.userName),
            backgroundColor = colors.primary,
            iconColor = if (isMomentum) colors.surface else colors.onPrimary,
            size = 44.dp,
            iconSize = 22.dp,
            shadowElevation = 0.dp
        )
        CircleButton(
            onClick = { onEvent(FriendsScreenEvent.RejectRequest(request)) },
            icon = Icons.Filled.Close,
            contentDescription = stringResource(R.string.reject_friend_request, request.userName),
            backgroundColor = if (isMomentum) Color(0xFF424752) else colors.surfaceContainerHighest,
            iconColor = colors.onSurface,
            size = 44.dp,
            iconSize = 22.dp,
            shadowElevation = 0.dp
        )
    }
}
