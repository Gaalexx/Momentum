package com.project.momentum.presentation.common.assets

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme


@Composable
fun TopBarTemplate(
    @StringRes label: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ((PaddingValues) -> Unit)
) {
    val bg = MaterialTheme.colorScheme.surface

    Scaffold(
        modifier = modifier
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .windowInsetsPadding(WindowInsets.systemBars),
        backgroundColor = bg,
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            AppTopBar(label = label, modifier = modifier) {
                BackCircleButton(onClick = onBackClick)
            }
        },
        content = content
    )
}

@Composable
fun AppTopBar(
    @StringRes label: Int,
    modifier: Modifier = Modifier,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    titleStyle: TextStyle = AppTextStyles.Headlines,
    titlePadding: PaddingValues = PaddingValues(0.dp),
    navigationIcon: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.fillMaxWidth()) {
        navigationIcon()
        Text(
            text = stringResource(label),
            modifier = Modifier.align(Alignment.Center).padding(titlePadding),
            color = titleColor,
            style = titleStyle,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview
@Composable
fun TopBarTemplatePreview() = MomentumTheme {
    TopBarTemplate(
        label = R.string.template_label,
        onBackClick = {}
    ) {}
}
