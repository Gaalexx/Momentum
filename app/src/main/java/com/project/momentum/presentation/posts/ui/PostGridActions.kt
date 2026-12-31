package com.project.momentum.presentation.posts.ui

import com.project.momentum.presentation.common.assets.DialogInfo
import com.project.momentum.presentation.posts.viewmodel.GalleryEvent
import com.project.momentum.presentation.posts.viewmodel.PostsState

internal fun PostsState.postDialogInfo(
    onEvent: (GalleryEvent) -> Unit
): DialogInfo.PostDialogInfo {
    return DialogInfo.PostDialogInfo(
        selectedPost = selectedPost,
        onHidePost = { onEvent(GalleryEvent.OnHidePost) },
        onDeletePost = { onEvent(GalleryEvent.OnDeletePost) }
    )
}

internal fun PostsState.hiddenDialogInfo(
    onEvent: (GalleryEvent) -> Unit
): DialogInfo.Hidden {
    return DialogInfo.Hidden(
        selectedPost = selectedPost,
        onShowPost = { onEvent(GalleryEvent.OnShowPost) }
    )
}
