package com.project.momentum.presentation.common.assets

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.project.momentum.R
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
fun TemplateAuthorizationScreen(
    value: String,
    @StringRes label: Int,
    @StringRes title: Int,
    @StringRes subButtonText: Int,
    onValueChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    onSubButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    onVkAuthClick: (() -> Unit)? = null,
    placeholder: String? = null,
    isError: Boolean = false,
    errorText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    continueColors: ButtonColors = ButtonDefaults.buttonColors(),
    continueText: String = stringResource(R.string.button_continue)
) {
    val bg = MaterialTheme.colorScheme.surface

    TopBarTemplate(
        label = label,
        onBackClick = onBackClick,
        modifier = modifier
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .background(bg)
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(title),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    style = AppTextStyles.Headlines,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.medium_padding))
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.small_padding)))
                GlassTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = placeholder,
                    isError = isError,
                    errorText = errorText,
                    keyboardOptions = keyboardOptions,
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.small_padding)))
                ContinueButton(
                    onClick = onContinueClick,
                    modifier = Modifier.height(dimensionResource(R.dimen.button_size)),
                    text = continueText,
                    colors = continueColors
                )

                SubButton(
                    text = subButtonText,
                    onClick = onSubButtonClick
                )

                if (onVkAuthClick != null) {
                    Row(
                        modifier = modifier
                            .padding(dimensionResource(R.dimen.medium_padding))
                            .clickable(onClick = onVkAuthClick),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small_padding)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.vk_logo),
                            contentDescription = null,
                            modifier = Modifier.size(dimensionResource(R.dimen.button_size))
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TemplateAuthorizationScreenPreview() = MomentumTheme {
    TemplateAuthorizationScreen(
        value = "input text",
        label = R.string.template_label,
        title = R.string.template_page_title,
        subButtonText = R.string.template_sub_button,
        onValueChange = {},
        onBackClick = {},
        onContinueClick = {},
        onSubButtonClick = {},
        onVkAuthClick = {}
    )
}
