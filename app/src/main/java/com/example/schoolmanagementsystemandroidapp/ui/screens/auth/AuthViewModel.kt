package com.example.schoolmanagementsystemandroidapp.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.schoolmanagementsystemandroidapp.data.local.TokenManager
import com.example.schoolmanagementsystemandroidapp.data.model.AuthResponse
import com.example.schoolmanagementsystemandroidapp.data.model.Role
import com.example.schoolmanagementsystemandroidapp.data.repository.AuthRepository
import com.example.schoolmanagementsystemandroidapp.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val selectedRole: Role = Role.PARENT,
    val emailOrUserId: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val authResponse: AuthResponse? = null,
    // Forgot Password Flow
    val forgotEmail: String = "",
    val resetCode: String = "",
    val newPassword: String = "",
    val forgotStep: Int = 1, // 1: Email, 2: Code & New Password
    val forgotInfoMessage: String? = null,
    val forgotSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        // Pre-fill initial role or saved state if needed
        val savedRole = tokenManager.getRole()
        if (savedRole != null) {
            _uiState.value = _uiState.value.copy(selectedRole = savedRole)
        }
    }

    fun selectRole(role: Role) {
        _uiState.value = _uiState.value.copy(selectedRole = role, errorMessage = null)
    }

    fun onUserIdChanged(value: String) {
        _uiState.value = _uiState.value.copy(emailOrUserId = value, errorMessage = null)
    }

    fun onPasswordChanged(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = null)
    }

    fun login(onSuccess: (Role) -> Unit) {
        val state = _uiState.value
        if (state.emailOrUserId.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Please enter both User ID/Email and Password.")
            return
        }

        _uiState.value = state.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            when (val res = authRepository.login(state.emailOrUserId.trim(), state.password, state.selectedRole)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        authResponse = res.data,
                        errorMessage = null
                    )
                    onSuccess(res.data.user.role)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
                Result.Loading -> {}
            }
        }
    }

    // Forgot password handlers
    fun onForgotEmailChanged(value: String) {
        _uiState.value = _uiState.value.copy(forgotEmail = value, errorMessage = null)
    }

    fun onResetCodeChanged(value: String) {
        _uiState.value = _uiState.value.copy(resetCode = value, errorMessage = null)
    }

    fun onNewPasswordChanged(value: String) {
        _uiState.value = _uiState.value.copy(newPassword = value, errorMessage = null)
    }

    fun requestPasswordResetCode() {
        val email = _uiState.value.forgotEmail.trim()
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Please enter your registered email address.")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            when (val res = authRepository.requestPasswordReset(email)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        forgotStep = 2,
                        forgotInfoMessage = res.data,
                        errorMessage = null
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
                Result.Loading -> {}
            }
        }
    }

    fun resetPassword(onSuccess: () -> Unit) {
        val state = _uiState.value
        _uiState.value = state.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            when (val res = authRepository.resetPassword(state.forgotEmail.trim(), state.resetCode.trim(), state.newPassword)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        forgotSuccess = true,
                        forgotInfoMessage = res.data
                    )
                    onSuccess()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
                Result.Loading -> {}
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        authRepository.logout()
        _uiState.value = AuthUiState()
        onLoggedOut()
    }
}
