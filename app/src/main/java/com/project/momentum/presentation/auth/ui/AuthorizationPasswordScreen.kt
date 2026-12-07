package com.project.momentum.presentation.auth.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.auth.models.LoginState
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
fun AuthorizationPasswordScreen(
    uiState: LoginState,
    onValueChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    onSubButtonClick: () -> Unit,
    onVkAuthClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    val submit = {
        focus.clearFocus()
        onContinueClick()
    }
    val error = authErrorText(uiState)
    AuthFormLayout(onBackClick, modifier) { scale ->
        Spacer(Modifier.height(90.dp * scale))
        AuthTitle(R.string.auth_password_login)
        Spacer(Modifier.height(30.dp * scale))
        AuthInput(
            uiState.userData.password,
            onValueChange,
            R.string.placeholder_password,
            KeyboardType.Password,
            ContentType.Password,
            !uiState.isLoading,
            error,
            submit,
        )
        AuthErrorSpace(error, 100.dp * scale)
        AuthPrimaryButton(R.string.auth_log_in, uiState.isLoading, submit)
        Spacer(Modifier.height(25.dp * scale))
        AuthAlternative(R.string.button_use_code, !uiState.isLoading, onSubButtonClick)
        Spacer(Modifier.height(97.dp * scale))
        AuthVkButton(!uiState.isLoading, onVkAuthClick)
    }
}

@Preview(locale = "ru", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun AuthorizationPasswordScreenPreview() {
    MomentumTheme {
        AuthorizationPasswordScreen(LoginState(), {}, {}, {}, {}, {})
    }
}
