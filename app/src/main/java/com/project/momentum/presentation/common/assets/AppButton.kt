package com.project.momentum.presentation.common.assets

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.ConstColours

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ConstColours.MAIN_BRAND_BLUE,
    contentColor: Color = ConstColours.WHITE,
    textStyle: TextStyle = AppTextStyles.ButtonText,
    enabled: Boolean = true,
    loadingLabel: String? = null,
    shape: Shape = RoundedCornerShape(dimensionResource(R.dimen.control_corner_radius)),
    maxLines: Int = 1,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled && loadingLabel == null,
        shape = shape,
        contentPadding = contentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = if (loadingLabel != null) containerColor else Color.Unspecified,
            disabledContentColor = if (loadingLabel != null) contentColor else Color.Unspecified,
        ),
    ) {
        if (loadingLabel != null) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp).semantics { contentDescription = loadingLabel },
                color = contentColor,
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                text = text,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                style = textStyle.copy(textAlign = TextAlign.Center),
            )
        }
    }
}

enum class FormButtonStyle { Primary, Secondary }

@Composable
fun FormButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: FormButtonStyle = FormButtonStyle.Primary,
    enabled: Boolean = true,
    loadingLabel: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val primary = style == FormButtonStyle.Primary
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = if (primary) 54.dp else 52.dp),
        containerColor = if (primary) colors.primary else colors.secondary,
        contentColor = if (primary) colors.onPrimary else colors.onSecondary,
        textStyle = MaterialTheme.typography.labelLarge,
        enabled = enabled,
        loadingLabel = loadingLabel,
        shape = MaterialTheme.shapes.large,
        maxLines = Int.MAX_VALUE,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    )
}
