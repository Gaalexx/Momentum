package com.project.momentum.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R
import com.project.momentum.presentation.common.theme.AuthTypography

@Composable
internal fun AppLoadingScreen() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxSize().background(colors.background).safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painterResource(R.drawable.auth_momentum_mark),
            contentDescription = null,
            modifier = Modifier.size(88.dp, 46.dp),
            tint = colors.primary,
        )
        Text(
            text = stringResource(R.string.app_name),
            modifier = Modifier.padding(top = 72.dp, bottom = 42.dp),
            style = AuthTypography.headlineLarge,
            fontSize = 34.sp,
            color = colors.onBackground,
        )
        LinearProgressIndicator(
            modifier = Modifier.size(88.dp, 4.dp),
            trackColor = colors.outline,
        )
    }
}
