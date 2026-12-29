package com.project.momentum.presentation.friends.ui.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.domain.friends.model.User
import com.project.momentum.presentation.common.assets.ActionSheet
import com.project.momentum.presentation.common.assets.AppButton
import com.project.momentum.presentation.common.assets.AppTextField
import com.project.momentum.presentation.common.assets.FormButton
import com.project.momentum.presentation.common.assets.FormButtonStyle
import com.project.momentum.presentation.common.assets.ProfileAvatar
import com.project.momentum.presentation.friends.viewmodel.FriendsScreenEvent
import com.project.momentum.presentation.friends.viewmodel.SelectedIndex

@Composable
internal fun AddFriendDialog(
    value: String,
    selectedIndex: SelectedIndex,
    onEvent: (FriendsScreenEvent) -> Unit,
    errorText: String?
) {
    val colors = MaterialTheme.colorScheme
    val byEmail = selectedIndex == SelectedIndex.EMAIL
    val label = stringResource(if (byEmail) R.string.email else R.string.login)
    val sendRequest = {
        val identifier = value.trim()
        if (identifier.isNotEmpty()) {
            val request = if (byEmail) {
                FriendsScreenEvent.CreateFriendRequest.EmailRequest(identifier)
            } else {
                FriendsScreenEvent.CreateFriendRequest.LoginRequest(identifier)
            }
            onEvent(request)
        }
    }

    ActionSheet(
        title = R.string.friend_search,
        onDismiss = { onEvent(FriendsScreenEvent.ShowAddFriendDialogEvent(false)) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .background(colors.surfaceVariant, MaterialTheme.shapes.large)
                .padding(4.dp)
        ) {
            listOf(SelectedIndex.EMAIL, SelectedIndex.LOGIN).forEach { method ->
                val selected = selectedIndex == method
                val title = if (method == SelectedIndex.EMAIL) R.string.by_email else R.string.by_login
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.medium)
                        .background(if (selected) colors.primary else Color.Transparent)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onEvent(FriendsScreenEvent.ChangeSelectedIndex(method)) }
                        )
                        .heightIn(min = 39.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(title),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Spacer(Modifier.height(35.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        AppTextField(
            value = value,
            onValueChange = { onEvent(FriendsScreenEvent.AddFriendQueryChange(it)) },
            modifier = Modifier.semantics { contentDescription = label },
            isError = errorText != null,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (byEmail) KeyboardType.Email else KeyboardType.Text,
                imeAction = ImeAction.Send
            ),
            keyboardActions = KeyboardActions(onSend = { sendRequest() })
        )
        Box(modifier = Modifier.heightIn(min = 104.dp)) {
            if (errorText != null) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        FormButton(
            text = stringResource(R.string.send_request),
            onClick = sendRequest,
            enabled = value.isNotBlank()
        )
    }
}

@Composable
internal fun DeleteFriendDialog(
    friend: User,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    ActionSheet(title = R.string.remove_friend_title, onDismiss = onDismiss) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            ProfileAvatar(
                name = friend.name,
                url = friend.avatarUrl,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = friend.name,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(46.dp))
        AppButton(
            text = stringResource(R.string.remove_friend),
            onClick = onAccept,
            textStyle = MaterialTheme.typography.labelLarge,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        )
        Spacer(Modifier.height(12.dp))
        FormButton(
            text = stringResource(R.string.button_cancel),
            onClick = onDismiss,
            style = FormButtonStyle.Secondary
        )
    }
}
