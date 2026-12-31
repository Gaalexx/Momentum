package com.project.momentum.presentation.settings.models

enum class DeleteAccountError {
    SendFailed,
    InvalidCode,
    DeletionFailed
}

data class DeleteAccountState(
    val code: String = "",
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val error: DeleteAccountError? = null,
    val showConfirmationDialog: Boolean = false
)
