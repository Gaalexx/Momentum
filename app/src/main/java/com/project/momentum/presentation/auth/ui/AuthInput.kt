package com.project.momentum.presentation.auth.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project.momentum.presentation.common.assets.AppTextField
import com.project.momentum.presentation.common.theme.AuthScreenStyle
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
internal fun AuthInput(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes label: Int,
    keyboardType: KeyboardType,
    autofill: ContentType,
    enabled: Boolean,
    errorMessage: String?,
    onSubmit: () -> Unit,
    imeAction: ImeAction = ImeAction.Done,
    @StringRes placeholder: Int? = null,
) {
    val caption = stringResource(label)
    Box(Modifier.heightIn(min = 23.dp), contentAlignment = Alignment.CenterStart) {
        Text(
            caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall
        )
    }
    Spacer(Modifier.height(4.dp))
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder?.let { stringResource(it) },
        isError = errorMessage != null,
        enabled = enabled,
        modifier = Modifier.semantics {
            contentDescription = caption
            contentType = autofill
            if (errorMessage != null) error(errorMessage)
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        visualTransformation = if (keyboardType == KeyboardType.Password) PasswordVisualTransformation() else VisualTransformation.None,
    )
}

internal const val AuthCodeLength = 6

@Composable
internal fun AuthCodeInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    sms: Boolean,
    enabled: Boolean,
    errorMessage: String?,
    onSubmit: () -> Unit,
    showPlaceholders: Boolean = false,
) {
    var selection by remember { mutableStateOf(TextRange(value.length)) }
    var focused by remember { mutableStateOf(false) }
    val fieldValue = TextFieldValue(value, selection)
    BasicTextField(
        value = fieldValue,
        onValueChange = { edited ->
            val digits = edited.text.filter { it in '0'..'9' }.take(AuthCodeLength)
            fun digitIndex(index: Int) =
                edited.text.take(index).count { it in '0'..'9' }.coerceAtMost(AuthCodeLength)
            selection =
                TextRange(digitIndex(edited.selection.start), digitIndex(edited.selection.end))
            if (digits != value) onValueChange(digits)
        },
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .semantics {
                contentDescription = label
                if (sms) contentType = ContentType.SmsOtpCode
                if (errorMessage != null) error(errorMessage)
            },
        singleLine = true, enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        decorationBox = { innerField ->
            Box {
                Box(
                    Modifier
                        .matchParentSize()
                        .alpha(0f), contentAlignment = Alignment.CenterStart
                ) { innerField() }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(AuthCodeLength) { index ->
                        val digit = value.getOrNull(index)
                        val active =
                            index == fieldValue.selection.end && (focused || value.isEmpty())
                        val shape = MaterialTheme.shapes.medium
                        val outline = when {
                            errorMessage != null -> Modifier.border(
                                1.5.dp, MaterialTheme.colorScheme.error, shape
                            )

                            active -> Modifier.border(
                                1.5.dp, MaterialTheme.colorScheme.primary, shape
                            )

                            else -> Modifier
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 62.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, shape)
                                .then(outline),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (digit != null) {
                                Text(
                                    digit.toString(),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.headlineMedium,
                                )
                            } else if (active) {
                                Spacer(
                                    Modifier
                                        .size(2.dp, 23.dp)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            } else if (showPlaceholders) {
                                Spacer(
                                    Modifier
                                        .size(6.dp, 2.dp)
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}


@Composable
@Preview
fun AuthCodeInputPreview() {
    MomentumTheme {
        AuthScreenStyle {
            AuthCodeInput(
                value = "1234",
                onValueChange = {},
                label = "Preview",
                sms = false,
                enabled = true,
                errorMessage = null,
                onSubmit = {}
            )
        }
    }
}
