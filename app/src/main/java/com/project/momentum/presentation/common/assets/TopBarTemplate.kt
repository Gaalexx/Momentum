package com.project.momentum.presentation.common.assets

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.theme.AuthScreenStyle

@Composable
internal fun ScreenTopBar(
    @StringRes title: Int,
    onBackClick: () -> Unit,
    action: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleButton(
            onClick = onBackClick,
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.button_back),
        )
        Text(
            text = stringResource(title),
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { action() }
    }
}

@Composable
internal fun FormScreen(
    @StringRes title: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) = AuthScreenStyle {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .wrapContentWidth()
            .widthIn(max = dimensionResource(R.dimen.form_max_width))
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenTopBar(title, onBackClick)
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.screen_horizontal_padding))
                .padding(bottom = 24.dp),
            content = content
        )
    }
}

@Composable
internal fun FormError(message: String?, height: Dp = dimensionResource(R.dimen.form_action_spacing)) {
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = height), contentAlignment = Alignment.TopStart
    ) {
        if (message != null) {
            Text(
                message,
                Modifier
                    .padding(vertical = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
