package com.project.momentum.presentation.common.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
fun TextFieldRegistration(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    errorText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = MaterialTheme.colorScheme

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        supportingText = {
            if (isError && errorText != null) {
                Text(
                    text = errorText,
                    modifier = Modifier.fillMaxWidth(),
                    style = AppTextStyles.SupportingText,
                    textAlign = TextAlign.Center
                )
            }
        },
        placeholder = { if (placeholder != null)
            Text (
                text = placeholder,
                modifier = Modifier.fillMaxWidth(),
                style = AppTextStyles.MainText,
                textAlign = TextAlign.Center
            )
        },
        textStyle = AppTextStyles.MainText.copy(textAlign = TextAlign.Center),
        isError = isError,
        keyboardOptions = keyboardOptions,
        maxLines = 1,
        shape = RoundedCornerShape(dimensionResource(R.dimen.control_corner_radius)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            errorTextColor = colors.onSurface,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outline,
            focusedContainerColor = colors.surfaceVariant,
            unfocusedContainerColor = colors.surfaceVariant,
            errorContainerColor = colors.surfaceVariant,
        )
    )
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    errorText: String? = null,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        isError = isError,
        textColor = textColor,
        keyboardOptions = keyboardOptions,
        appearance = TextFieldAppearance.Glass,
    ) {
        if (isError && errorText != null) {
            Text(
                text = errorText,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                style = AppTextStyles.SupportingText,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }
    }
}

internal enum class TextFieldAppearance { Glass, Outlined }

private data class FieldDecoration(
    val container: Modifier,
    val alignment: Alignment,
    val textStyle: TextStyle,
    val cursorColor: Color,
    val placeholderColor: Color,
)

@Composable
private fun TextFieldAppearance.decoration(textColor: Color, focused: Boolean, isError: Boolean): FieldDecoration {
    return when (this) {
        TextFieldAppearance.Glass -> {
            val shape = RoundedCornerShape(dimensionResource(R.dimen.control_corner_radius))
            val accent = if (isError) MaterialTheme.colorScheme.error else textColor
            FieldDecoration(
                container = Modifier
                    .background(textColor.copy(alpha = if (focused) 0.16f else 0.10f), shape)
                    .border(1.dp, if (focused) accent else accent.copy(alpha = 0.6f), shape)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                alignment = Alignment.Center,
                textStyle = AppTextStyles.MainText.copy(textAlign = TextAlign.Center),
                cursorColor = textColor,
                placeholderColor = textColor.copy(alpha = 0.4f),
            )
        }
        TextFieldAppearance.Outlined -> {
            val colors = MaterialTheme.colorScheme
            val shape = MaterialTheme.shapes.medium
            val borderColor = when {
                isError -> colors.error
                focused -> colors.primary
                else -> colors.outline
            }
            FieldDecoration(
                container = Modifier.heightIn(min = 48.dp)
                    .background(colors.surfaceVariant, shape)
                    .border(1.25.dp, borderColor, shape)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                alignment = Alignment.CenterStart,
                textStyle = MaterialTheme.typography.bodyMedium,
                cursorColor = colors.primary,
                placeholderColor = colors.onSurfaceVariant.copy(alpha = 0.82f),
            )
        }
    }
}

@Composable
internal fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    appearance: TextFieldAppearance = TextFieldAppearance.Outlined,
    supportingText: @Composable () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val decoration = appearance.decoration(textColor, isFocused, isError)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        interactionSource = interactionSource,
        textStyle = decoration.textStyle.copy(color = textColor),
        enabled = enabled,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        singleLine = true,
        cursorBrush = SolidColor(decoration.cursorColor),
        decorationBox = { innerTextField ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier.fillMaxWidth().then(decoration.container),
                    contentAlignment = decoration.alignment,
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            modifier = if (appearance == TextFieldAppearance.Glass) Modifier else Modifier.clearAndSetSemantics {},
                            style = decoration.textStyle,
                            color = decoration.placeholderColor,
                        )
                    }

                    innerTextField()
                }

                supportingText()
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun GlassTextFieldPreview() = MomentumTheme {
    Column(Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
        Text("Standard Registration:", color = MaterialTheme.colorScheme.onSurface)
        TextFieldRegistration(
            value = "",
            onValueChange = {},
            placeholder = "Введите текст..."
        )

        Spacer(Modifier.height(24.dp))

        Text("Glass Design (BasicTextField + TextFieldState):", color = MaterialTheme.colorScheme.onSurface)
        GlassTextField(
            value = "",
            onValueChange = {},
            isError = true
        )
    }
}
