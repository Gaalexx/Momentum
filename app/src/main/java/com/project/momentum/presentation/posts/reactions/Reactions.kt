package com.project.momentum.presentation.posts.reactions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.project.momentum.domain.posts.model.ReactionData
import com.project.momentum.domain.posts.model.ReactionType
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
fun ReactionButton(
    emoji: String,
    size: Dp,
    onClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .height(size)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji,
            style = AppTextStyles.MainText,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun ReactionButtonWithCounter(
    emoji: ReactionType,
    counter: Int,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    avatarURL: String? = null,
    onClick: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val bg = if (isActive) colors.primary.copy(alpha = 0.3f) else colors.surfaceVariant.copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = emoji.emoji,
                style = AppTextStyles.MainText,
                color = colors.onSurface,
            )
            if (counter == 1 && avatarURL != null) {
                AsyncImage(
                    model = avatarURL,
                    contentDescription = null,
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(50))
                )
            }
            else {
                Text(
                    text = counter.toString(),
                    style = AppTextStyles.MainText,
                    color = colors.onSurface,
                )
            }
        }
    }
}

@Composable
fun ReactionsDialog(
//    isOwner: Boolean,
//    onHidePost: () -> Unit,
//    onDeletePost: () -> Unit,
    onReactionClick: (ReactionType) -> Unit,
    content: @Composable (() -> Unit)
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    Column(
//        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier,
            contentAlignment = Alignment.Center
        ) {
            val availableWidth = maxWidth - 16.dp
            val itemApproxWidth = with(LocalDensity.current) { 20.sp.toDp() } + 16.dp
            val maxVisibleItems = (availableWidth / itemApproxWidth).toInt()

            val reactions = ReactionType.entries
            if (!isExpanded) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp),
                ) {
                    if (reactions.size > maxVisibleItems) {
                        reactions.take(maxVisibleItems - 1).forEach { reaction ->
                            ReactionButton(
                                emoji = reaction.emoji,
                                size = itemApproxWidth,
                                onClick = remember(reaction.serverKey) { { onReactionClick(reaction) } }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(itemApproxWidth)
                                .aspectRatio(1f)
                                .clickable(onClick = remember { { isExpanded = true } }), // TODO открыть расширенный список эмодзи
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    } else {
                        reactions.forEach { reaction ->
                            ReactionButton(
                                emoji = reaction.emoji,
                                size = itemApproxWidth,
                                onClick = remember(reaction.serverKey) { { onReactionClick(reaction) } }
                            )
                        }

                    }
                }
            } else {
                LazyVerticalGrid (
                    columns = GridCells.FixedSize(itemApproxWidth),
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(20))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    horizontalArrangement = Arrangement.Absolute.Center,
                    userScrollEnabled = true,
                ) {
                    items(
                        items = ReactionType.entries,
                        key = { it.serverKey }
                    ) {
                        ReactionButton(
                            emoji = it.emoji,
                            size = itemApproxWidth,
                            onClick = remember(it.serverKey) { { onReactionClick(it) } }
                        )
                    }
                }
            }
        }

        if (!isExpanded) {
            content()
//            PostDialogContent(
//                onHidePost = onHidePost,
//                onDeletePost = onDeletePost,
//                isOwner = isOwner
//            )
        }
    }
}



@Composable
fun ReactionsRow(
    curUser: String,
    reactionsData: List<ReactionData>,
    onReactionClick: (ReactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow (
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        contentPadding = PaddingValues(4.dp),
        userScrollEnabled = true,
        modifier = modifier.fillMaxWidth()
    ) {
        items(
            items = reactionsData.sortedByDescending{ it.users.size },
            key = { it.emoji.serverKey }
        ) {
            ReactionButtonWithCounter(
                emoji = it.emoji,
                counter = it.users.size,
                modifier = Modifier
                    .width(60.dp)
                    .fillMaxHeight(),
                isActive = curUser in it.users,
                onClick = remember(it.emoji.serverKey) { { onReactionClick(it.emoji) } }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReactionsDialogPreview() {
    MomentumTheme {
        ReactionsDialog(
//            isOwner = true,
            onReactionClick = { _ -> },
//            onHidePost = {},
//            onDeletePost = {},
        ) {
            PostDialogContent(
                isOwner = true,
                onHidePost = {},
                onDeletePost = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReactionButtonPreview() {
    MomentumTheme {
        Row {
            ReactionButton(
                emoji = ReactionType.LIKE.emoji,
                size = 40.dp
            )
            ReactionButtonWithCounter(
                emoji = ReactionType.LIKE,
                counter = 4,
                modifier = Modifier.width(60.dp)
            )
            ReactionButtonWithCounter(
                emoji = ReactionType.LIKE,
                counter = 5,
                isActive = true,
                modifier = Modifier.width(60.dp)
            )
        }
    }
}
