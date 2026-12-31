package com.project.momentum.presentation.auth.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.FormButton
import com.project.momentum.presentation.common.assets.FormButtonStyle
import com.project.momentum.presentation.common.assets.FormScreen

@Composable
internal fun AuthFormLayout(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    registrationStep: Int? = null,
    content: @Composable () -> Unit,
) {
    val title = if (registrationStep == null) R.string.label_authorization else R.string.label_create_account
    FormScreen(title, onBackClick, modifier) {
        if (registrationStep != null) {
            val stepDescription = stringResource(R.string.auth_step, registrationStep)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
                    .semantics { contentDescription = stepDescription },
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val colors = MaterialTheme.colorScheme
                repeat(3) { index ->
                    val color = if (index < registrationStep) colors.primary else colors.outline
                    Spacer(Modifier.weight(1f).height(4.dp).background(color, CircleShape))
                }
            }
        }
        content()
    }
}

@Composable
internal fun AuthTitle(@StringRes text: Int) {
    Text(
        stringResource(text),
        Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics { heading() },
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.headlineLarge,
    )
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
internal fun AuthPrimaryButton(@StringRes text: Int, isLoading: Boolean, onClick: () -> Unit) {
    FormButton(
        text = stringResource(text),
        onClick = onClick,
        loadingLabel = if (isLoading) stringResource(R.string.auth_loading) else null,
    )
}

@Composable
internal fun AuthAlternative(@StringRes text: Int, enabled: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    ) {
        Text(
            text = stringResource(text),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center
        )
    }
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
