package com.project.momentum.presentation.common.assets

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal enum class PostGridLayout(val padding: Dp, val spacing: Dp, val radius: Dp) {
    Profile(20.dp, 4.dp, 14.dp),
    Gallery(20.dp, 8.dp, 17.dp),
    Hidden(8.dp, 4.dp, 8.dp)
}
