package com.project.momentum.presentation.auth.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.presentation.auth.models.LoginState
import com.project.momentum.presentation.common.assets.FormError
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews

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
    AuthFormLayout(onBackClick, modifier) {
        Spacer(Modifier.height(dimensionResource(R.dimen.form_action_spacing)))
        AuthTitle(R.string.auth_password_login)
        Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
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
        FormError(error)
        AuthPrimaryButton(R.string.auth_log_in, uiState.isLoading, submit)
        Spacer(Modifier.height(16.dp))
        AuthAlternative(R.string.button_use_code, !uiState.isLoading, onSubButtonClick)
        Spacer(Modifier.height(dimensionResource(R.dimen.form_action_spacing)))
        AuthVkButton(!uiState.isLoading, onVkAuthClick)
    }
}

@PhonePreviews
@Composable
private fun AuthorizationPasswordScreenPreview() {
    MomentumTheme {
        AuthorizationPasswordScreen(LoginState(), {}, {}, {}, {}, {})
    }
}
