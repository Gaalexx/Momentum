package com.project.momentum.presentation.contentcreation.ui.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R
import com.project.momentum.domain.friends.model.User
import com.project.momentum.presentation.common.assets.ProfileAvatar

@Composable
internal fun RecipientPicker(
    friends: List<User>,
    selectedIds: List<String>,
    loading: Boolean,
    failed: Boolean,
    onRetry: () -> Unit,
    enabled: Boolean,
    onToggle: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.share_recipients),
            style = MaterialTheme.typography.titleLarge, fontSize = 19.sp,
            color = colors.onSurface, modifier = Modifier.weight(1f)
        )
        if (friends.isNotEmpty()) {
            Text(
                if (selectedIds.isEmpty()) stringResource(R.string.share_none)
                else stringResource(R.string.share_selected, selectedIds.size),
                color = if (selectedIds.isEmpty()) colors.error else colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
    if (friends.isEmpty()) {
        val message = when {
            loading -> R.string.friends_screen_search_loading
            failed -> R.string.share_friends_error
            else -> R.string.friends_screen_no_friends_support_mess
        }
        Text(
            stringResource(message), color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
        if (failed) {
            TextButton(onClick = onRetry) { Text(stringResource(R.string.offline_retry)) }
        }
        return
    }

    LazyRow(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        items(friends, key = { it.id }) { friend ->
            val selected = friend.id in selectedIds
            val name = friend.name.ifBlank { friend.email.substringBefore('@') }
            Column(
                Modifier.width(72.dp).toggleable(selected, enabled = enabled, role = Role.Checkbox) {
                    onToggle(friend.id)
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(Modifier.size(52.dp)) {
                    ProfileAvatar(
                        name = name, url = friend.avatarUrl,
                        modifier = Modifier.size(52.dp)
                            .border(2.dp, if (selected) colors.primary else Color.Transparent, CircleShape)
                            .padding(3.dp)
                    )
                    if (selected) {
                        Icon(
                            Icons.Filled.Check, null,
                            Modifier.align(Alignment.BottomEnd).size(19.dp)
                                .background(colors.primary, CircleShape).padding(3.dp),
                            tint = colors.onPrimary
                        )
                    }
                }
                Text(
                    name, color = if (selected) colors.onSurface else colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall, fontSize = 13.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
    if (selectedIds.isEmpty()) {
        Text(
            stringResource(R.string.snackbar_select_friend), color = colors.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
        )
    }
}
