package com.project.momentum.presentation.common.assets

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ActionSheet(
    @StringRes title: Int,
    onDismiss: () -> Unit,
    inset: Boolean = true,
    showCloseButton: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val panel = if (inset) {
        Modifier
            .padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
            .background(colors.surfaceContainerHighest, RoundedCornerShape(26.dp))
    } else {
        Modifier
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (inset) Color.Transparent else colors.surfaceVariant,
        scrimColor = colors.scrim.copy(alpha = if (inset) 0.79f else 0.25f),
        dragHandle = null,
        shape = if (inset) RectangleShape else RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = panel
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 14.dp, top = 9.dp, bottom = 28.dp)
        ) {
            Spacer(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(42.dp, 4.dp)
                    .background(colors.onSurfaceVariant, CircleShape)
            )
            Spacer(Modifier.height(13.dp))
            Row(
                modifier = Modifier.padding(start = if (inset) 0.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = if (inset) 25.sp else 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f).semantics { heading() }
                )
                if (showCloseButton) {
                    CircleButton(
                        onClick = onDismiss,
                        icon = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.close_sheet),
                        backgroundColor = if (inset) colors.surfaceVariant else colors.surfaceContainerHighest,
                    )
                }
            }
            Spacer(Modifier.height(if (inset) 24.dp else 14.dp))
            content()
        }
    }
}
