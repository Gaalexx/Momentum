package com.project.momentum.presentation.settings.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.R
import com.project.momentum.presentation.auth.ui.AuthAlternative
import com.project.momentum.presentation.auth.ui.AuthCodeInput
import com.project.momentum.presentation.auth.ui.AuthCodeLength
import com.project.momentum.presentation.auth.ui.AuthErrorSpace
import com.project.momentum.presentation.auth.ui.AuthHint
import com.project.momentum.presentation.auth.ui.AuthTitle
import com.project.momentum.presentation.common.common.LoadingOverlay
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.settings.models.DeleteAccountError
import com.project.momentum.presentation.settings.models.DeleteAccountState
import com.project.momentum.presentation.settings.viewmodel.DeleteAccountViewModel
import com.project.momentum.presentation.settings.viewmodel.DeleteEvent

@Composable
fun DeleteAccountCheckCodeScreenRoot(
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    viewModel: DeleteAccountViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.accountDeleted.collect { onContinueClick() }
    }

    DeleteAccountCheckCodeScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBackClick = onBackClick
    )
}

@Composable
internal fun DeleteAccountCheckCodeScreen(
    state: DeleteAccountState,
    onEvent: (DeleteEvent) -> Unit,
    onBackClick: () -> Unit
) {
    if (state.isDeleting) {
        BackHandler {}
        LoadingOverlay()
        return
    }

    val focusManager = LocalFocusManager.current
    var incomplete by remember(state.code, state.isLoading) { mutableStateOf(false) }
    val message = if (incomplete) R.string.auth_incomplete_code else when (state.error) {
        DeleteAccountError.SendFailed -> R.string.settings_send_failed
        DeleteAccountError.InvalidCode -> R.string.auth_bad_email_code
        DeleteAccountError.DeletionFailed -> R.string.settings_delete_failed
        null -> null
    }
    val error = message?.let { stringResource(it) }

    fun submit() {
        if (state.code.length != AuthCodeLength) {
            incomplete = true
            return
        }
        focusManager.clearFocus()
        onEvent(DeleteEvent.CheckCode)
    }

    SettingsLayout(R.string.label_delete_account, onBackClick) { scale ->
        Spacer(Modifier.height(86.dp * scale))
        AuthTitle(R.string.settings_delete_title)
        Spacer(Modifier.height(13.dp * scale))
        Box(Modifier.heightIn(min = 52.dp), contentAlignment = Alignment.CenterStart) {
            AuthHint(R.string.settings_delete_hint)
        }
        Spacer(Modifier.height(28.dp * scale))
        AuthCodeInput(
            value = state.code,
            onValueChange = { onEvent(DeleteEvent.UpdateCode(it)) },
            label = stringResource(R.string.auth_code_label),
            sms = false,
            enabled = !state.isLoading && !state.showConfirmationDialog,
            errorMessage = error,
            onSubmit = ::submit,
            showPlaceholders = true
        )
        Spacer(Modifier.height(21.dp * scale))
        AuthErrorSpace(error, 62.dp * scale)
        SettingsAction(
            label = R.string.button_delete_account,
            onClick = ::submit,
            modifier = Modifier.heightIn(min = 54.dp),
            destructive = true,
            loading = state.isLoading
        )
        Spacer(Modifier.height(21.dp * scale))
        AuthAlternative(R.string.button_send_code_again, enabled = !state.isLoading) {
            focusManager.clearFocus()
            onEvent(DeleteEvent.SendCodeAgain)
        }

        if (state.showConfirmationDialog) {
            SettingsSheet(
                title = R.string.settings_delete_confirmation,
                description = R.string.settings_delete_description,
                action = R.string.button_delete_account,
                cancel = R.string.settings_cancel,
                destructive = true,
                onAction = { onEvent(DeleteEvent.ConfirmDelete) },
                onDismiss = { onEvent(DeleteEvent.CancelDelete) }
            )
        }
    }
}

@Preview(locale = "ru", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun DeleteAccountCheckCodeScreenPreview() {
    MomentumTheme {
        DeleteAccountCheckCodeScreen(DeleteAccountState(), {}, {})
    }
}

@Preview(locale = "ru", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun DeleteAccountErrorPreview() {
    MomentumTheme {
        DeleteAccountCheckCodeScreen(
            state = DeleteAccountState(code = "123456", error = DeleteAccountError.InvalidCode),
            onEvent = {},
            onBackClick = {}
        )
    }
}
