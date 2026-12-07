package com.project.momentum.presentation.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.project.momentum.presentation.auth.models.LoginState
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
fun PasswordRecoveryScreen(
    uiState: LoginState,
    onValueChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    onSubButtonClick: () -> Unit,
    onVkAuthClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthCodeForm(
        registration = false,
        uiState = uiState,
        onValueChange = onValueChange,
        onBackClick = onBackClick,
        onContinueClick = onContinueClick,
        onSubButtonClick = onSubButtonClick,
        onVkAuthClick = onVkAuthClick,
        modifier = modifier,
    )
}

@Preview(locale = "ru", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun PasswordRecoveryScreenPreview() {
    MomentumTheme {
        PasswordRecoveryScreen(LoginState(), {}, {}, {}, {}, {})
    }
}
