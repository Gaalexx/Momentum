package com.project.momentum.presentation.posts.ui

import com.project.momentum.R
import com.project.momentum.presentation.common.theme.MomentumTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project.momentum.presentation.contentcreation.ui.assets.CameraTopBar
import com.project.momentum.presentation.common.theme.AppTextStyles

@Composable
fun NoPostsYet(
    modifier: Modifier = Modifier,
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(2f))
        Text(
            modifier = Modifier,
            text = stringResource(R.string.no_posts_yet),
            color = MaterialTheme.colorScheme.onSurface,
            style = AppTextStyles.MainText
        )
        Spacer(Modifier.weight(3f))
    }


}


@Preview(showBackground = true)
@Composable
fun NoPostsYetPreview() = MomentumTheme {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        CameraTopBar(
            onProfileClick = {},
            onGoToSettings = {},
            onGoToFriends = {},
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .fillMaxWidth()
                .height(50.dp)
                .padding(horizontal = 14.dp),
        )
        NoPostsYet()
    }
}