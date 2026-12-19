package com.qazan.app.presentation.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.repository.AuthRepository
import com.qazan.app.domain.usecase.CredentialField
import com.qazan.app.domain.usecase.ValidateCredentialsUseCase
import com.qazan.app.presentation.common.labelRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isSignUp: Boolean = false,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val invalidFields: Set<CredentialField> = emptySet(),
    val isLoading: Boolean = false,
    @StringRes val messageRes: Int? = null,
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val validateCredentials: ValidateCredentialsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, invalidFields = it.invalidFields - CredentialField.EMAIL) }

    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(password = value, invalidFields = it.invalidFields - CredentialField.PASSWORD)
    }

    fun onConfirmPasswordChange(value: String) = _uiState.update {
        it.copy(
            confirmPassword = value,
            invalidFields = it.invalidFields - CredentialField.CONFIRM_PASSWORD,
        )
    }

    fun onModeChange() = _uiState.update {
        it.copy(isSignUp = !it.isSignUp, confirmPassword = "", invalidFields = emptySet())
    }

    /** On success the session changes, and the NavHost opens the recipes by itself. */
    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return

        val invalidFields = validateCredentials(
            email = state.email,
            password = state.password,
            confirmPassword = state.confirmPassword.takeIf { state.isSignUp },
        )
        _uiState.update { it.copy(invalidFields = invalidFields, isLoading = invalidFields.isEmpty()) }
        if (invalidFields.isNotEmpty()) return

        viewModelScope.launch {
            val email = state.email.trim()
            val result = if (state.isSignUp) {
                authRepository.signUp(email, state.password)
            } else {
                authRepository.signIn(email, state.password)
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    messageRes = (result as? AppResult.Failure)?.error?.labelRes,
                )
            }
        }
    }

    fun onMessageShown() = _uiState.update { it.copy(messageRes = null) }
}
