package com.project.momentum.presentation.posts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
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
    val margin = dimensionResource(R.dimen.screen_horizontal_padding)
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .widthIn(max = dimensionResource(R.dimen.form_max_width))
                .fillMaxWidth()
                .padding(start = margin, end = margin, top = 8.dp, bottom = margin / 2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleButton(
                onClick = onGoToGallery,
                icon = Icons.Outlined.Collections,
                contentDescription = stringResource(R.string.gallery_title),
                size = 52.dp,
                enabled = enabled,
            )
            AppButton(
                text = stringResource(R.string.reply),
                onClick = onReply,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                enabled = enabled,
                textStyle = MaterialTheme.typography.labelLarge,
                contentPadding = PaddingValues(8.dp),
                maxLines = Int.MAX_VALUE,
            )
            CircleButton(
                onClick = onMore,
                icon = Icons.Outlined.MoreHoriz,
                contentDescription = stringResource(R.string.icon_more),
                size = 52.dp,
                enabled = enabled,
            )
        }
    }
}
