package com.project.momentum.presentation.common.assets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.project.momentum.R

@Composable
private fun friendsButtonHeight(): Dp {
    val fontSize = MaterialTheme.typography.titleMedium.fontSize
    return with(LocalDensity.current) { maxOf(48.dp, fontSize.toDp() + 16.dp) }
}

@Composable
internal fun mainTopBarHeight(): Dp = friendsButtonHeight() + 8.dp

@Composable
internal fun MainTopBar(
    onProfileClick: () -> Unit,
    onGoToFriends: () -> Unit,
    onGoToSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(mainTopBarHeight()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleButton(
            onClick = onProfileClick,
            icon = Icons.Outlined.AccountCircle,
            contentDescription = stringResource(R.string.button_profile),
        )
        FriendsPillButton(
            onClick = onGoToFriends,
            modifier = Modifier.weight(1f, fill = false)
                .padding(horizontal = 8.dp)
                .height(friendsButtonHeight()),
        )
        CircleButton(
            onClick = onGoToSettings,
            icon = Icons.Filled.Settings,
            contentDescription = stringResource(R.string.button_settings),
        )
    }
}
