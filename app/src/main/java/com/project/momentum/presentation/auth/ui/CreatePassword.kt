package com.project.momentum.presentation.auth.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.auth.models.LoginState
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.auth.viewmodel.ErrorLogin

@Composable
fun CreatePasswordScreen(
    uiState: LoginState,
    passwordRepetition: String,
    onValueChangeFirst: (String) -> Unit,
    onValueChangeSecond: (String) -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    val submit = {
        focus.clearFocus()
        onContinueClick()
    }
    val error = authErrorText(uiState)
    val mismatch = uiState.errorMessage == ErrorLogin.PasswordError.NOT_MATCH
    AuthFormLayout(onBackClick, modifier, registrationStep = 3) { scale ->
        Spacer(Modifier.height(47.dp * scale))
        AuthTitle(R.string.auth_create_password)
        AuthHint(R.string.auth_password_hint)
        Spacer(Modifier.height(34.dp * scale))
        AuthInput(
            uiState.userData.password,
            onValueChangeFirst,
            R.string.placeholder_password,
            KeyboardType.Password,
            ContentType.NewPassword,
            !uiState.isLoading,
            error.takeUnless { mismatch },
            submit,
            imeAction = ImeAction.Next,
        )
        AuthErrorSpace(error.takeUnless { mismatch }, 23.dp * scale)
        AuthInput(
            passwordRepetition,
            onValueChangeSecond,
            R.string.placeholder_password_repetition,
            KeyboardType.Password,
            ContentType.NewPassword,
            !uiState.isLoading,
            error.takeIf { mismatch },
            submit,
        )
        AuthErrorSpace(error.takeIf { mismatch }, 95.dp * scale)
        AuthPrimaryButton(R.string.auth_create_account, uiState.isLoading, submit)
    }
}

@Preview(locale = "ru", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun CreatePasswordScreenPreview() {
    MomentumTheme {
        CreatePasswordScreen(LoginState(), "", {}, {}, {}, {})
    }
}
