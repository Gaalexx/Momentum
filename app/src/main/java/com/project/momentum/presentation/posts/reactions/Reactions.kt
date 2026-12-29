package com.project.momentum.presentation.posts.reactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.domain.posts.model.ReactionData
import com.project.momentum.domain.posts.model.ReactionType
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
fun ReactionButtonWithCounter(
    emoji: ReactionType,
    counter: Int,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    onClick: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        checked = isActive,
        onCheckedChange = { onClick() },
        modifier = modifier,
        shape = CircleShape,
        color = if (isActive) colors.primaryContainer else colors.surfaceVariant,
        contentColor = if (isActive) colors.onPrimaryContainer else colors.onSurface,
    ) {
        Row(
            modifier = Modifier
                .widthIn(min = 64.dp)
                .heightIn(min = 36.dp)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            Text(emoji.emoji, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            Text(counter.toString(), style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
fun ReactionsRow(
    curUser: String,
    reactionsData: List<ReactionData>,
    onReactionClick: (ReactionType) -> Unit,
    onAddReaction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(
            items = reactionsData.sortedByDescending { it.users.size },
            key = { it.emoji.serverKey },
        ) { reaction ->
            ReactionButtonWithCounter(
                emoji = reaction.emoji,
                counter = reaction.users.size,
                isActive = curUser in reaction.users,
                onClick = { onReactionClick(reaction.emoji) },
            )
        }
        item {
            CircleButton(
                onClick = onAddReaction,
                icon = Icons.Rounded.Add,
                modifier = Modifier.minimumInteractiveComponentSize(),
                contentDescription = stringResource(R.string.post_add_reaction),
                size = 44.dp,
                iconSize = 20.dp,
                shadowElevation = 0.dp,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReactionButtonPreview() {
    MomentumTheme {
        Row {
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
