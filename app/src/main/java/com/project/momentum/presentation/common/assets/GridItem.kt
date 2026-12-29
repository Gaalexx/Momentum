package com.project.momentum.presentation.common.assets

import com.project.momentum.domain.posts.model.PostData

sealed class GridItem {
    data class Post(val post: PostData) : GridItem()
    data object PlusButton : GridItem()
}
