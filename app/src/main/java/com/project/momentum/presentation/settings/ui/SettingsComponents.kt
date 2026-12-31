package com.project.momentum.presentation.settings.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.ActionSheet
import com.project.momentum.presentation.common.assets.AppButton
import com.project.momentum.presentation.common.assets.FormScreen

@Composable
internal fun SettingsLayout(
    @StringRes title: Int,
    onBackClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val scheme = if (colors.surface == colorResource(R.color.momentum_background)) {
        colors.copy(
            tertiary = Color(0xFFFFB64E),
            error = Color(0xFFFF8C96),
            errorContainer = Color(0xFF452C35),
            onErrorContainer = Color(0xFFFF8C96),
            surfaceContainerHighest = Color(0xFF424752),
            scrim = Color(0xFF0C0D10)
        )
    } else colors

    MaterialTheme(colorScheme = scheme) {
        FormScreen(title, onBackClick, content = content)
    }
}

@Composable
internal fun SettingsHeading(@StringRes title: Int) {
    Box(
        modifier = Modifier.fillMaxWidth().heightIn(min = 24.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = stringResource(title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun SettingsAction(
    @StringRes label: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
    loading: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    AppButton(
        text = stringResource(label),
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        containerColor = if (destructive) colors.errorContainer else colors.primary,
        contentColor = if (destructive) colors.onErrorContainer else colors.onPrimary,
        loadingLabel = if (loading) stringResource(R.string.auth_loading) else null,
        textStyle = MaterialTheme.typography.labelLarge,
        shape = MaterialTheme.shapes.large,
        maxLines = Int.MAX_VALUE,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    )
}

@Composable
internal fun SettingsSheet(
    @StringRes title: Int,
    @StringRes description: Int,
    @StringRes action: Int,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    @StringRes cancel: Int? = null,
    destructive: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    ActionSheet(title = title, onDismiss = onDismiss, showCloseButton = false) {
        Box(Modifier.heightIn(min = 64.dp), contentAlignment = Alignment.CenterStart) {
            Text(
                text = stringResource(description),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 19.sp),
                color = colors.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(7.dp))
        SettingsAction(label = action, onClick = onAction, destructive = destructive)
        if (cancel != null) {
            Spacer(Modifier.height(11.dp))
            AppButton(
                text = stringResource(cancel),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                containerColor = colors.surfaceVariant,
                contentColor = colors.onSurface,
                shape = MaterialTheme.shapes.large,
                textStyle = MaterialTheme.typography.labelLarge,
                maxLines = Int.MAX_VALUE
            )
        }
    }
}

@Composable
internal fun Modifier.selectionCard(selected: Boolean, radius: Dp): Modifier {
    val shape = RoundedCornerShape(radius)
    val colors = MaterialTheme.colorScheme
    val outline = if (selected) Modifier.border(1.5.dp, colors.primary, shape) else Modifier
    return clip(shape).background(colors.surfaceVariant).then(outline)
}
