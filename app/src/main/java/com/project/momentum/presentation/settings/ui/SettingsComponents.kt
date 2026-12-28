package com.project.momentum.presentation.settings.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R
import com.project.momentum.presentation.auth.ui.AuthFormLayout
import com.project.momentum.presentation.common.assets.AppButton

@Composable
internal fun SettingsLayout(
    @StringRes title: Int,
    onBackClick: () -> Unit,
    content: @Composable (Float) -> Unit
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
        AuthFormLayout(onBackClick = onBackClick, title = title, content = content)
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

@OptIn(ExperimentalMaterial3Api::class)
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
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.Transparent,
        scrimColor = colors.scrim.copy(alpha = 0.79f),
        dragHandle = null,
        shape = RectangleShape
    ) {
        Column(
            modifier = Modifier
                .padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
                .fillMaxWidth()
                .background(colors.surfaceContainerHighest, RoundedCornerShape(26.dp))
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 28.dp)
        ) {
            Spacer(
                Modifier.align(Alignment.CenterHorizontally)
                    .size(54.dp, 4.dp)
                    .background(colors.onSurfaceVariant, CircleShape)
            )
            Spacer(Modifier.height(26.dp))
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 25.sp, fontWeight = FontWeight.Bold
                ),
                color = colors.onSurface,
                modifier = Modifier.semantics { heading() }.padding(vertical = 5.dp)
            )
            Spacer(Modifier.height(11.dp))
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
}

@Composable
internal fun Modifier.selectionCard(selected: Boolean, radius: Dp): Modifier {
    val shape = RoundedCornerShape(radius)
    val colors = MaterialTheme.colorScheme
    val outline = if (selected) Modifier.border(1.5.dp, colors.primary, shape) else Modifier
    return clip(shape).background(colors.surfaceVariant).then(outline)
}
