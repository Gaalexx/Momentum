package com.project.momentum.presentation.offline.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.FormButton
import com.project.momentum.presentation.common.theme.AuthScreenStyle
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews

@Composable
fun NoInternetScreen(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) = AuthScreenStyle {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
            .wrapContentWidth()
            .widthIn(max = dimensionResource(R.dimen.form_max_width))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.screen_horizontal_padding), vertical = 24.dp),
    ) {
        Icon(
            painterResource(R.drawable.auth_momentum_mark),
            contentDescription = null,
            modifier = Modifier.size(46.dp, 24.dp),
            tint = colors.primary,
        )
        Spacer(Modifier.weight(4f))
        Icon(
            Icons.Outlined.WifiOff,
            contentDescription = null,
            modifier = Modifier
                .size(64.dp)
                .background(colors.surfaceVariant, RoundedCornerShape(20.dp))
                .padding(16.dp),
            tint = colors.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.offline_title),
            modifier = Modifier.padding(top = dimensionResource(R.dimen.form_section_spacing), bottom = 14.dp),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onBackground,
        )
        Text(
            text = stringResource(R.string.offline_description),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        FormButton(
            text = stringResource(R.string.offline_reconnect),
            onClick = onRetryClick,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.form_action_spacing)),
        )
        Spacer(Modifier.weight(5f))
    }
}

@PhonePreviews
@Composable
private fun NoInternetScreenPreview() {
    MomentumTheme {
        NoInternetScreen(onRetryClick = {})
    }
}
