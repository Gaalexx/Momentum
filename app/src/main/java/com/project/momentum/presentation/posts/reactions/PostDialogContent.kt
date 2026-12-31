package com.project.momentum.presentation.posts.reactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.HideImage
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.DialogEventButton

@Composable
fun PostDialogContent(
    onHidePost: () -> Unit,
    onDeletePost: () -> Unit,
    isOwner: Boolean,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .width(IntrinsicSize.Max)
            .verticalScroll(rememberScrollState()),
    ) {
        DialogEventButton(
            text = R.string.button_hide_post_for_me,
            icon = Icons.Outlined.HideImage,
            onClick = onHidePost
        )
        if (isOwner) {
            DialogEventButton(
                text = R.string.button_delete_post,
                icon = Icons.Outlined.Delete,
                onClick = onDeletePost,
                textColor = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun ShowDialogContent(
    onShowPost: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .width(IntrinsicSize.Max)
            .verticalScroll(rememberScrollState()),
    ) {
        DialogEventButton(
            text = R.string.button_show_post_for_me,
            icon = Icons.Outlined.RemoveRedEye,
            onClick = onShowPost
        )
    }
}
