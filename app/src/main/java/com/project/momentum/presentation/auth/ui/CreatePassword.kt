package com.project.momentum.presentation.auth.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.auth.models.LoginState
import com.project.momentum.presentation.auth.viewmodel.ErrorLogin
import com.project.momentum.presentation.common.assets.FormError
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews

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
    AuthFormLayout(onBackClick, modifier, registrationStep = 3) {
        Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
        AuthTitle(R.string.auth_create_password)
        AuthHint(R.string.auth_password_hint)
        Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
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
        FormError(error.takeUnless { mismatch }, 16.dp)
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
        FormError(error.takeIf { mismatch })
        AuthPrimaryButton(R.string.auth_create_account, uiState.isLoading, submit)
    }
}

@PhonePreviews
@Composable
private fun CreatePasswordScreenPreview() {
    MomentumTheme {
        CreatePasswordScreen(LoginState(), "", {}, {}, {}, {})
    }
}
