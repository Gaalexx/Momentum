package com.project.momentum.presentation.common.assets


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
fun CaptionBasicLabel(
    text: String,
    modifier: Modifier = Modifier,
    placeholder: String = ""
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .background(colors.surface.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (text.isBlank()) placeholder else text,
            color = if (text.isBlank()) colors.onSurface.copy(alpha = 0.7f) else colors.onSurface,
            style = LocalTextStyle.current.copy(fontSize = 16.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
fun CaptionBasicLabelPreview() = MomentumTheme {
    CaptionBasicLabel(
        text = "",
        placeholder = "Placeholder"
    )
}