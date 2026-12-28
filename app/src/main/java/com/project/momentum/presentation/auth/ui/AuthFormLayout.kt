package com.project.momentum.presentation.auth.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.AppTopBar
import com.project.momentum.presentation.common.assets.CircleButton
import com.project.momentum.presentation.common.assets.FormButton
import com.project.momentum.presentation.common.assets.FormButtonStyle
import com.project.momentum.presentation.common.assets.SubButton
import com.project.momentum.presentation.common.theme.AuthScreenStyle

@Composable
internal fun AuthFormLayout(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    registrationStep: Int? = null,
    @StringRes title: Int = if (registrationStep == null) R.string.label_authorization else R.string.label_create_account,
    content: @Composable (spacingScale: Float) -> Unit,
) = AuthScreenStyle {
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val spacingScale = ((maxHeight - 440.dp) / 356.dp).coerceIn(0.25f, 1f)
        Column(
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            AppTopBar(
                label = title,
                modifier = Modifier.heightIn(min = 64.dp),
                titleColor = MaterialTheme.colorScheme.onSurface,
                titleStyle = MaterialTheme.typography.titleLarge,
                titlePadding = PaddingValues(horizontal = 66.dp, vertical = 12.dp),
            ) {
                CircleButton(
                    onClick = onBackClick,
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 16.dp),
                    contentDescription = stringResource(R.string.button_back),
                    size = 44.dp,
                    iconSize = 22.dp,
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                    iconColor = MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 0.dp,
                )
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                if (registrationStep != null) {
                    Spacer(Modifier.height(14.dp))
                    val stepDescription = stringResource(R.string.auth_step, registrationStep)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = stepDescription },
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        repeat(3) { index ->
                            val color =
                                if (index < registrationStep) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            Spacer(
                                Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .background(color, CircleShape)
                            )
                        }
                    }
                }
                content(spacingScale)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
internal fun AuthTitle(@StringRes text: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp), contentAlignment = Alignment.CenterStart
    ) {
        Text(
            stringResource(text),
            Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineLarge,
        )
    }
}

@Composable
internal fun AuthHint(@StringRes text: Int) {
    Text(
        stringResource(text),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
internal fun AuthErrorSpace(message: String?, height: Dp) {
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

@Composable
internal fun AuthPrimaryButton(@StringRes text: Int, isLoading: Boolean, onClick: () -> Unit) {
    FormButton(
        text = stringResource(text),
        onClick = onClick,
        loadingLabel = if (isLoading) stringResource(R.string.auth_loading) else null,
    )
}

@Composable
internal fun AuthAlternative(@StringRes text: Int, enabled: Boolean, onClick: () -> Unit) {
    SubButton(
        text = text,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        textColor = MaterialTheme.colorScheme.onSurface,
        textStyle = MaterialTheme.typography.labelMedium,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
internal fun AuthVkButton(enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 25.dp),
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
        Text(
            stringResource(R.string.auth_or),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
    }
    Spacer(Modifier.height(10.dp))
    FormButton(
        text = stringResource(R.string.auth_vk_id),
        onClick = onClick,
        style = FormButtonStyle.Secondary,
        enabled = enabled,
    )
}
