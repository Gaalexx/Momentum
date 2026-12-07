package com.project.momentum.presentation.common.assets

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.project.momentum.R
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
fun SubButton(
    @StringRes text: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    textStyle: TextStyle = AppTextStyles.SubButtonText,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(dimensionResource(R.dimen.medium_padding)),
) {
    Box(
        modifier = modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(text),
            modifier = Modifier.padding(contentPadding),
            color = textColor,
            textAlign = TextAlign.Center,
            style = textStyle,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SubButtonPreview() = MomentumTheme {
    Box(Modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        SubButton(text = R.string.template_sub_button, onClick = {})
    }
}
