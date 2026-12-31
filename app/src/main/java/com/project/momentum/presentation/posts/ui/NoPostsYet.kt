package com.project.momentum.presentation.posts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.mainTopBarHeight
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews

@Composable
fun NoPostsYet(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(top = mainTopBarHeight())
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(2f))
        Text(
            textAlign = TextAlign.Center,
            text = stringResource(R.string.no_posts_yet),
            color = MaterialTheme.colorScheme.onSurface,
            style = AppTextStyles.MainText
        )
        Spacer(Modifier.weight(3f))
    }
}

@PhonePreviews
@Composable
fun NoPostsYetPreview() = MomentumTheme {
    NoPostsYet()
}
