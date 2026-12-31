package com.project.momentum.presentation.common.assets

import com.project.momentum.domain.posts.model.PostData

sealed interface DialogInfo {
    val selectedPost: PostData?

    data class PostDialogInfo(
        override val selectedPost: PostData? = null,
        val onHidePost: () -> Unit = {},
        val onDeletePost: () -> Unit = {}
    ) : DialogInfo

    data class Hidden(
        override val selectedPost: PostData? = null,
        val onShowPost: () -> Unit = {}
    ) : DialogInfo
}
