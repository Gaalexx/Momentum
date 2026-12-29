package com.project.momentum.presentation.posts.reactions

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R
import com.project.momentum.domain.posts.model.PostData
import com.project.momentum.domain.posts.model.ReactionType
import com.project.momentum.presentation.common.assets.ActionSheet
import com.project.momentum.presentation.common.assets.DialogInfo

private const val ReactionsPerRow = 7
private val quickReactions = ReactionType.entries.take(ReactionsPerRow - 1)
private val extraReactions = ReactionType.entries.drop(quickReactions.size).chunked(ReactionsPerRow)

@Composable
internal fun PostActionSheet(
    post: PostData,
    currentUserId: String,
    info: DialogInfo,
    onReactionClick: (ReactionType) -> Unit,
    onDismiss: () -> Unit
) {
    ActionSheet(
        title = R.string.post_reaction_title,
        onDismiss = onDismiss,
        inset = false
    ) {
        ReactionPicker(
            post = post,
            currentUserId = currentUserId,
            onReactionClick = onReactionClick
        )
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 16.dp),
            color = MaterialTheme.colorScheme.outline
        )
        when (info) {
            is DialogInfo.Hidden -> PostAction(
                label = R.string.button_show_post_for_me,
                icon = Icons.Outlined.Visibility,
                onClick = info.onShowPost
            )

            is DialogInfo.PostDialogInfo -> {
                PostAction(
                    label = R.string.button_hide_post_for_me,
                    icon = Icons.Outlined.VisibilityOff,
                    onClick = info.onHidePost
                )
                if (post.isOwner) {
                    PostAction(
                        label = R.string.button_delete_post,
                        icon = Icons.Outlined.Delete,
                        color = MaterialTheme.colorScheme.error,
                        onClick = info.onDeletePost
                    )
                }
            }
        }
    }
}

@Composable
private fun ReactionPicker(
    post: PostData,
    currentUserId: String,
    onReactionClick: (ReactionType) -> Unit
) {
    var expanded by rememberSaveable(post.id) { mutableStateOf(false) }
    val rows = if (expanded) listOf(quickReactions) + extraReactions else listOf(quickReactions)

    rows.forEachIndexed { index, reactions ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            reactions.forEach { reaction ->
                val active = post.reactions.orEmpty().any {
                    it.emoji == reaction && currentUserId in it.users
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .semantics { selected = active }
                        .clickable(role = Role.Button) { onReactionClick(reaction) }
                        .heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = reaction.emoji,
                        fontSize = 23.sp,
                        maxLines = 1
                    )
                }
            }

            if (index == 0) {
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.Remove else Icons.Rounded.Add,
                        contentDescription = stringResource(
                            if (expanded) R.string.post_collapse_reactions else R.string.post_all_reactions
                        ),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(42.dp)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
                            .padding(10.dp)
                    )
                }
            } else if (reactions.size < ReactionsPerRow) {
                Spacer(Modifier.weight((ReactionsPerRow - reactions.size).toFloat()))
            }
        }
    }
}

@Composable
private fun PostAction(
    @StringRes label: Int,
    icon: ImageVector,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = stringResource(label),
            color = color,
            style = MaterialTheme.typography.titleSmall,
            fontSize = 16.sp
        )
    }
}
