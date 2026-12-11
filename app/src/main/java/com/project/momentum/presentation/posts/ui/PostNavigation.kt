package com.project.momentum.presentation.posts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.AppButton
import com.project.momentum.presentation.common.assets.CircleButton

@Composable
internal fun PostBottomBar(
    onGoToGallery: () -> Unit,
    onReply: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val bottomPadding = if (LocalConfiguration.current.screenHeightDp < 600) 8.dp else 28.dp
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = bottomPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PostIconButton(
                onClick = onGoToGallery,
                icon = Icons.Outlined.Collections,
                description = stringResource(R.string.gallery_title),
                size = 52.dp,
                enabled = enabled,
            )
            AppButton(
                text = stringResource(R.string.reply),
                onClick = onReply,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                enabled = enabled,
                textStyle = MaterialTheme.typography.labelLarge,
            )
            PostIconButton(
                onClick = onMore,
                icon = Icons.Outlined.MoreHoriz,
                description = stringResource(R.string.icon_more),
                size = 52.dp,
                enabled = enabled,
            )
        }
    }
}

@Composable
private fun PostIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    description: String,
    size: Dp,
    enabled: Boolean = true,
) {
    CircleButton(
        onClick = onClick,
        icon = icon,
        contentDescription = description,
        size = size,
        iconSize = 22.dp,
        iconColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 0.dp,
        enabled = enabled,
    )
}
