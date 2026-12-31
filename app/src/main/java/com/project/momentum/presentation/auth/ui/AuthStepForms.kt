package com.project.momentum.presentation.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.project.momentum.R
import com.project.momentum.domain.auth.model.LoginType
import com.project.momentum.presentation.auth.models.LoginState
import com.project.momentum.presentation.auth.viewmodel.ErrorLogin
import com.project.momentum.presentation.common.assets.FormError

@Composable
internal fun AuthAccountForm(
    registration: Boolean,
    uiState: LoginState,
    onValueChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    onSubButtonClick: () -> Unit,
    onVkAuthClick: () -> Unit,
    modifier: Modifier,
) {
    val byEmail = registration || uiState.loginType == LoginType.EMAIL
    val focus = LocalFocusManager.current
    val submit = {
        focus.clearFocus()
        onContinueClick()
    }
    val error = authErrorText(uiState)
    AuthFormLayout(
        onBackClick, modifier, registrationStep = if (registration) 1 else null
    ) {
        if (registration) {
            Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
            Box(
                Modifier
                    .size(58.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Person,
                    null,
                    Modifier.size(30.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(16.dp))
        } else {
            Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
            Icon(
                painterResource(R.drawable.auth_momentum_mark),
                null,
                Modifier.width(52.dp).aspectRatio(1.92f),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
        }
        AuthTitle(
            when {
                registration -> R.string.auth_your_email
                byEmail -> R.string.auth_email_login
                else -> R.string.auth_phone_login
            }
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
        AuthInput(
            value = if (byEmail) uiState.userData.email else uiState.userData.phone.orEmpty(),
            onValueChange = onValueChange,
            label = if (byEmail) R.string.auth_email_label else R.string.auth_phone_label,
            placeholder = if (byEmail) R.string.auth_email_example else R.string.auth_phone_example,
            keyboardType = if (byEmail) KeyboardType.Email else KeyboardType.Phone,
            autofill = if (byEmail) ContentType.EmailAddress else ContentType.PhoneNumber,
            enabled = !uiState.isLoading, errorMessage = error, onSubmit = submit,
        )
        FormError(error)
        AuthPrimaryButton(
            if (registration) R.string.auth_get_code else R.string.button_continue,
            uiState.isLoading,
            submit
        )
        Spacer(Modifier.height(16.dp))
        AuthAlternative(
            when {
                registration -> R.string.button_already_have_account
                byEmail -> R.string.button_authorization_by_phone_number
                else -> R.string.button_authorization_by_email
            }, !uiState.isLoading, onSubButtonClick
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.form_action_spacing)))
        AuthVkButton(!uiState.isLoading, onVkAuthClick)
    }
}

@Composable
internal fun AuthCodeForm(
    registration: Boolean,
    uiState: LoginState,
    onValueChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    onSubButtonClick: () -> Unit,
    onVkAuthClick: () -> Unit,
    modifier: Modifier,
) {
    val sms = uiState.loginType == LoginType.PHONE
    val code = uiState.userData.verificationCode
    var showIncompleteCode by rememberSaveable(code, sms) { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val submit = {
        if (code.length == AuthCodeLength && code.all { it in '0'..'9' }) {
            focus.clearFocus()
            onContinueClick()
        } else {
            showIncompleteCode = true
        }
    }
    val error =
        if (showIncompleteCode) stringResource(R.string.auth_incomplete_code) else authErrorText(
            uiState
        )
    AuthFormLayout(
        onBackClick, modifier, registrationStep = if (registration) 2 else null
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
        Box(
            Modifier
                .size(52.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (sms) Icons.Outlined.Sms else Icons.Outlined.Email,
                null,
                Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(16.dp))
        AuthTitle(if (sms) R.string.auth_sms_code else R.string.auth_email_code)
        AuthHint(if (sms) R.string.auth_sms_code_hint else R.string.auth_email_code_hint)
        Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
        AuthCodeInput(
            value = code,
            onValueChange = onValueChange,
            label = stringResource(R.string.auth_code_label),
            sms = sms,
            enabled = !uiState.isLoading,
            errorMessage = error,
            onSubmit = submit,
        )
        FormError(error)
        AuthPrimaryButton(
            if (registration) R.string.auth_confirm_email else R.string.auth_log_in,
            uiState.isLoading,
            submit
        )
        Spacer(Modifier.height(16.dp))
        AuthAlternative(
            when {
                registration -> R.string.button_send_code_again
                sms -> R.string.button_use_email
                else -> R.string.button_use_phone_number
            }, !uiState.isLoading, onSubButtonClick
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.form_action_spacing)))
        AuthVkButton(!uiState.isLoading, onVkAuthClick)
    }
}

@Composable
internal fun authErrorText(state: LoginState): String? {
    if (!state.isError) return null
    val byEmail = state.loginType == LoginType.EMAIL
    val message = when (state.errorMessage) {
        ErrorLogin.LoginError.ALREADY_EXISTS_IN_DB -> if (byEmail) R.string.auth_email_taken else R.string.error_text_phone_already_exists_in_db

        ErrorLogin.LoginError.INVALID_FORMAT -> if (byEmail) R.string.auth_bad_email else R.string.auth_bad_phone
        ErrorLogin.PasswordError.INVALID -> R.string.auth_bad_password
        ErrorLogin.CodeError.INVALID -> if (byEmail) R.string.auth_bad_email_code else R.string.auth_bad_sms_code
        else -> return handlingErrorLogin(state)
    }
    return stringResource(message)
}
