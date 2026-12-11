package com.project.momentum.presentation.posts.ui

import com.project.momentum.R
import com.project.momentum.presentation.common.assets.mainTopBarHeight
import com.project.momentum.presentation.common.theme.MomentumTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.project.momentum.presentation.common.theme.AppTextStyles

@Composable
fun NoPostsYet(
    modifier: Modifier = Modifier,
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(top = mainTopBarHeight()),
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
    NoPostsYet()
}
