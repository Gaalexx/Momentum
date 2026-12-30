package com.project.momentum.presentation.contentcreation.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.project.momentum.R
import com.project.momentum.domain.friends.model.User
import com.project.momentum.presentation.common.assets.AppButton
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.contentcreation.ui.assets.RecipientPicker
import com.project.momentum.presentation.contentcreation.viewmodel.ContentCreationViewModel
import com.project.momentum.presentation.contentcreation.viewmodel.MediaDraft
import com.project.momentum.presentation.contentcreation.viewmodel.UploadState
import com.project.momentum.presentation.posts.viewmodel.GalleryEvent
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel
import kotlinx.coroutines.CancellationException

@Composable
internal fun SendPanel(
    draft: MediaDraft,
    compact: Boolean,
    upload: UploadState,
    sending: Boolean,
    vm: ContentCreationViewModel,
    postsViewModel: PostsViewModel,
    onClose: () -> Unit
) {
    val uri = draft.uri
    var retry by remember { mutableStateOf(false) }
    val friendsResult by produceState<Result<List<User>>?>(null, retry) {
        value = null
        value = try {
            Result.success(vm.loadRecipients())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
        }
    }
    val friends = friendsResult?.getOrNull().orEmpty()
    val friendIds = remember(friends) { friends.map { it.id } }
    var selection by rememberSaveable { mutableStateOf<List<String>?>(null) }
    val recipients = selection?.filter { it in friendIds } ?: friendIds
    var caption by rememberSaveable { mutableStateOf("") }
    var closing by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(friendIds) {
        if (selection == null && friendIds.isNotEmpty()) selection = friendIds
    }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    LaunchedEffect(upload, lifecycle, closing, uri) {
        if (lifecycle != Lifecycle.State.RESUMED || uri == null) return@LaunchedEffect
        if (upload == UploadState.Success) {
            postsViewModel.onEvent(GalleryEvent.OnLoadPosts)
            vm.reset()
            onClose()
        } else if (closing && !sending) {
            vm.discardContent(uri)
            onClose()
        }
    }

    fun discard() {
        if (!sending) {
            focus.clearFocus()
            closing = true
        }
    }

    BackHandler { discard() }
    Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 446.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))
                CaptionField(caption, { caption = it }, enabled = !sending)
                Spacer(Modifier.height(if (compact) 16.dp else 28.dp))
                RecipientPicker(
                    friends = friends,
                    selectedIds = recipients,
                    loading = friendsResult == null,
                    failed = friendsResult?.isFailure == true,
                    onRetry = { retry = !retry },
                    enabled = !sending,
                    onToggle = { id ->
                        selection = if (id in recipients) recipients - id else recipients + id
                    }
                )
                when (val status = upload) {
                    is UploadState.Uploading -> UploadProgress(status.progress)
                    UploadState.Error -> Text(
                        stringResource(R.string.share_error), color = colors.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    )
                    else -> Unit
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp, bottom = if (compact) 12.dp else 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!sending) {
                    CircleButton(
                        onClick = ::discard, icon = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.share_discard),
                        size = 52.dp, iconSize = 22.dp, iconColor = colors.onSurface,
                        shadowElevation = 0.dp, enabled = !closing
                    )
                }
                AppButton(
                    text = stringResource(if (sending) R.string.share_uploading else R.string.button_send),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = uri != null && recipients.isNotEmpty() && !sending && !closing,
                    onClick = {
                        focus.clearFocus()
                        if (uri != null) vm.send(uri, draft.type, caption, recipients)
                    }
                )
            }
        }
    }
}

@Composable
private fun CaptionField(caption: String, onChange: (String) -> Unit, enabled: Boolean) {
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    val style = MaterialTheme.typography.bodySmall.copy(fontSize = 16.sp, lineHeight = 22.sp)
    BasicTextField(
        value = caption, onValueChange = onChange, enabled = enabled, singleLine = true,
        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
        textStyle = style.copy(color = colors.onSurface), cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
        decorationBox = { input ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Outlined.Edit, null, Modifier.size(20.dp),
                    tint = if (focused) colors.primary else colors.onSurfaceVariant
                )
                Box(Modifier.weight(1f)) {
                    if (caption.isEmpty()) {
                        Text(stringResource(R.string.share_caption), color = colors.onSurfaceVariant, style = style)
                    }
                    input()
                }
            }
        }
    )
    HorizontalDivider(color = if (focused) colors.primary else colors.outlineVariant)
}

@Composable
private fun UploadProgress(progress: Int?) {
    Row(
        Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(stringResource(R.string.share_progress), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium)
        if (progress != null) {
            Text(stringResource(R.string.share_percentage, progress), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium)
        }
    }
    val modifier = Modifier.fillMaxWidth().height(5.dp)
    if (progress == null) LinearProgressIndicator(modifier)
    else LinearProgressIndicator(progress = { progress / 100f }, modifier = modifier)
}
