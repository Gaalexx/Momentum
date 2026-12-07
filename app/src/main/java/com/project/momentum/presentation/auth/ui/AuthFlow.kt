package com.project.momentum.presentation.auth.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.domain.auth.model.LoginType
import com.project.momentum.presentation.auth.models.LoginState
import com.project.momentum.presentation.auth.models.LoginStep
import com.project.momentum.presentation.auth.viewmodel.AuthorizationViewModel
import com.project.momentum.presentation.auth.viewmodel.LoginViewModel
import com.project.momentum.presentation.auth.viewmodel.RegistrationViewModel

@Composable
internal fun RegistrationFlow(
    onExit: () -> Unit,
    onLogin: () -> Unit,
    onAuthenticated: () -> Unit,
    onVkAuth: () -> Unit,
) {
    val model: RegistrationViewModel = hiltViewModel()
    AuthFlow(model, onExit, onAuthenticated) { state, back, submit ->
        when (state.currentStep) {
            LoginStep.LOGIN -> CreateAccountScreen(
                uiState = state,
                onValueChange = model::updateUserEmail,
                onBackClick = back,
                onContinueClick = submit,
                onSubButtonClick = onLogin,
                onVkAuthClick = onVkAuth,
            )

            LoginStep.VERIFICATION -> InsertCodeScreen(
                uiState = state,
                onValueChange = model::updateUserCode,
                onBackClick = back,
                onContinueClick = submit,
                onSubButtonClick = model::sendCodeAgain,
                onVkAuthClick = onVkAuth,
            )

            LoginStep.PASSWORD -> CreatePasswordScreen(
                uiState = state,
                passwordRepetition = model.passwordRepetition,
                onValueChangeFirst = model::updateUserPassword,
                onValueChangeSecond = model::updateUserPasswordRepetition,
                onBackClick = back,
                onContinueClick = submit,
            )

            LoginStep.PASSWORD_RECOVERY, LoginStep.COMPLETED -> Unit
        }
    }
}

@Composable
internal fun SignInFlow(
    onExit: () -> Unit,
    onAuthenticated: () -> Unit,
    onVkAuth: () -> Unit,
) {
    val model: AuthorizationViewModel = hiltViewModel()
    AuthFlow(model, onExit, onAuthenticated) { state, back, submit ->
        when (state.currentStep) {
            LoginStep.LOGIN -> AuthorizationAccountScreen(
                uiState = state,
                onValueChange = if (state.loginType == LoginType.EMAIL) model::updateUserEmail else model::updateUserPhone,
                onBackClick = back,
                onContinueClick = submit,
                onSubButtonClick = model::switchLoginType,
                onVkAuthClick = onVkAuth,
            )

            LoginStep.PASSWORD, LoginStep.PASSWORD_RECOVERY -> AuthorizationPasswordScreen(
                uiState = state,
                onValueChange = model::updateUserPassword,
                onBackClick = back,
                onContinueClick = submit,
                onSubButtonClick = model::onCodeAuthorization,
                onVkAuthClick = onVkAuth,
            )

            LoginStep.VERIFICATION -> PasswordRecoveryScreen(
                uiState = state,
                onValueChange = model::updateUserCode,
                onBackClick = back,
                onContinueClick = submit,
                onSubButtonClick = {
                    model.returnToPreviousForm()
                    model.previousStep()
                    model.switchLoginType()
                },
                onVkAuthClick = onVkAuth,
            )

            LoginStep.COMPLETED -> Unit
        }
    }
}

@Composable
private fun AuthFlow(
    model: LoginViewModel,
    onExit: () -> Unit,
    onAuthenticated: () -> Unit,
    content: @Composable (state: LoginState, back: () -> Unit, submit: () -> Unit) -> Unit,
) {
    val state by model.state.collectAsStateWithLifecycle()
    var submitted by rememberSaveable(state.currentStep, state.loginType) { mutableStateOf(false) }
    val back = {
        if (state.currentStep == LoginStep.LOGIN || state.isLoading) {
            onExit()
        } else {
            model.returnToPreviousForm()
        }
    }
    BackHandler(enabled = state.currentStep != LoginStep.LOGIN, onBack = back)
    if (state.currentStep == LoginStep.COMPLETED) {
        LaunchedEffect(model) { onAuthenticated() }
    } else {
        content(state.copy(isError = submitted && state.isError), back) {
            if (!model.state.value.isLoading) {
                submitted = true
                model.nextStep()
            }
        }
    }
}

private fun LoginViewModel.returnToPreviousForm() {
    if (!state.value.canGoBack) validateCurrentStep()
    previousStep()
    if (state.value.currentStep == LoginStep.PASSWORD_RECOVERY) previousStep()
}
