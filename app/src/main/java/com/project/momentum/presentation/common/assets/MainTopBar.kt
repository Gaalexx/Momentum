package com.project.momentum.presentation.common.assets

import androidx.compose.foundation.layout.Box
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
    return with(LocalDensity.current) { maxOf(40.dp, fontSize.toDp() + 16.dp) }
}

@Composable
internal fun mainTopBarHeight(): Dp = maxOf(56.dp, friendsButtonHeight() + 8.dp)

@Composable
internal fun MainTopBar(
    onProfileClick: () -> Unit,
    onGoToFriends: () -> Unit,
    onGoToSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = MaterialTheme.colorScheme.onSurface
    Box(modifier.fillMaxWidth().height(mainTopBarHeight()).padding(horizontal = 16.dp)) {
        CircleButton(
            onClick = onProfileClick,
            icon = Icons.Outlined.AccountCircle,
            contentDescription = stringResource(R.string.button_profile),
            size = 44.dp,
            iconSize = 22.dp,
            iconColor = tint,
            shadowElevation = 0.dp,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        FriendsPillButton(
            onClick = onGoToFriends,
            height = friendsButtonHeight(),
            iconSize = 16.dp,
            contentColor = tint,
            elevation = 0.dp,
            modifier = Modifier.align(Alignment.Center),
        )
        CircleButton(
            onClick = onGoToSettings,
            icon = Icons.Filled.Settings,
            contentDescription = stringResource(R.string.button_settings),
            size = 44.dp,
            iconSize = 22.dp,
            iconColor = tint,
            shadowElevation = 0.dp,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}
