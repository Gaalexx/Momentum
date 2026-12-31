package com.project.momentum.presentation.settings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.momentum.domain.settings.repository.DeleteAccountRepository
import com.project.momentum.presentation.settings.models.DeleteAccountError
import com.project.momentum.presentation.settings.models.DeleteAccountState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface DeleteEvent {
    data class UpdateCode(val code: String) : DeleteEvent
    data object SendCodeAgain : DeleteEvent
    data object CheckCode : DeleteEvent
    data object ConfirmDelete : DeleteEvent
    data object CancelDelete : DeleteEvent
}

@HiltViewModel
class DeleteAccountViewModel @Inject constructor(
    private val repository: DeleteAccountRepository
) : ViewModel() {
    private val _state = MutableStateFlow(DeleteAccountState())
    val state = _state.asStateFlow()

    private val _accountDeleted = Channel<Unit>(Channel.BUFFERED)
    val accountDeleted = _accountDeleted.receiveAsFlow()

    init {
        sendCode()
    }

    fun onEvent(event: DeleteEvent) {
        val current = state.value
        if (current.isLoading || current.isDeleting) return

        when (event) {
            is DeleteEvent.UpdateCode -> if (!current.showConfirmationDialog) {
                _state.update { it.copy(code = event.code, error = null) }
            }
            DeleteEvent.SendCodeAgain -> if (!current.showConfirmationDialog) sendCode()
            DeleteEvent.CheckCode -> if (!current.showConfirmationDialog) checkCode(current.code)
            DeleteEvent.ConfirmDelete -> if (current.showConfirmationDialog) deleteAccount()
            DeleteEvent.CancelDelete -> _state.update { it.copy(showConfirmationDialog = false) }
        }
    }

    private fun sendCode() {
        _state.value = DeleteAccountState(isLoading = true)
        viewModelScope.launch {
            val sent = try {
                repository.sendCode()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            _state.value = DeleteAccountState(
                error = if (sent) null else DeleteAccountError.SendFailed
            )
        }
    }

    private fun checkCode(code: String) {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val valid = repository.checkUserCode(code).getOrDefault(false)
            _state.update {
                it.copy(
                    isLoading = false,
                    error = if (valid) null else DeleteAccountError.InvalidCode,
                    showConfirmationDialog = valid
                )
            }
        }
    }

    private fun deleteAccount() {
        _state.update { it.copy(isDeleting = true, showConfirmationDialog = false) }
        viewModelScope.launch {
            if (repository.deleteAccount().getOrDefault(false)) {
                _accountDeleted.send(Unit)
            } else {
                _state.update { it.copy(isDeleting = false, error = DeleteAccountError.DeletionFailed) }
            }
        }
    }
}
