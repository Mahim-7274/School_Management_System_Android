package com.example.schoolmanagementsystemandroidapp.data.repository

import com.example.schoolmanagementsystemandroidapp.data.local.MockDataProvider
import com.example.schoolmanagementsystemandroidapp.data.local.TokenManager
import com.example.schoolmanagementsystemandroidapp.data.model.*
import com.example.schoolmanagementsystemandroidapp.data.remote.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

class AuthRepository(private val tokenManager: TokenManager) {

    suspend fun login(emailOrUserId: String, password: String, role: Role): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            // Attempt live API login first
            val response = ApiClient.apiService.login(LoginRequest(emailOrUserId, password, role))
            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                if (authResponse.user.role != role) {
                    return@withContext Result.Error("The account role does not match the selected role (${role.toDisplayName()}).")
                }
                tokenManager.saveAuthData(
                    authResponse.token,
                    authResponse.user.id,
                    authResponse.user.email,
                    authResponse.user.role,
                    authResponse.name,
                    authResponse.profileId
                )
                return@withContext Result.Success(authResponse)
            }
        } catch (e: Exception) {
            // Fall back to Mock Provider for offline / demo mode
        }

        // Mock verification
        val account = MockDataProvider.accounts.find {
            (it.email.equals(emailOrUserId, ignoreCase = true) || it.admissionNo.equals(emailOrUserId, ignoreCase = true) || it.userId.toString() == emailOrUserId)
        }

        if (account == null) {
            return@withContext Result.Error("Invalid User ID or Email.")
        }

        if (account.passwordHash != password) {
            return@withContext Result.Error("Incorrect password.")
        }

        if (account.role != role) {
            return@withContext Result.Error("Role mismatch. This account is registered as ${account.role.toDisplayName()}, not ${role.toDisplayName()}.")
        }

        val children = if (account.role == Role.PARENT) {
            val parent = MockDataProvider.parents.find { it.userId == account.userId }
            parent?.children ?: MockDataProvider.students.filter { student ->
                student.parents.any { it.id == parent?.id || parent?.name == it.name }
            }
        } else emptyList()

        val authResponse = AuthResponse(
            token = "jwt_mock_token_${account.userId}_${System.currentTimeMillis()}",
            user = User(account.userId, account.email, account.role),
            profileId = account.profileId,
            name = account.name,
            phone = account.phone,
            email = account.email,
            admissionNo = account.admissionNo,
            sectionId = account.sectionId,
            sectionName = account.sectionName,
            rollNo = account.rollNo,
            children = children
        )

        tokenManager.saveAuthData(
            authResponse.token,
            account.userId,
            account.email,
            account.role,
            account.name,
            account.profileId
        )

        Result.Success(authResponse)
    }

    suspend fun requestPasswordReset(email: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            ApiClient.apiService.forgotPassword(ForgotPasswordRequest(email))
        } catch (e: Exception) {
            // Ignore offline error
        }
        // Always show the same neutral message per rule 6.3
        Result.Success("If an account exists with this email, a 6-digit password reset code has been sent. It expires in 15 minutes.")
    }

    suspend fun resetPassword(email: String, code: String, newPassword: String): Result<String> = withContext(Dispatchers.IO) {
        if (code.length != 6 || !code.all { it.isDigit() }) {
            return@withContext Result.Error("Verification code must be a 6-digit number.")
        }
        if (newPassword.length < 4) {
            return@withContext Result.Error("Password must be at least 4 characters long.")
        }

        try {
            val res = ApiClient.apiService.resetPassword(ResetPasswordRequest(email, code, newPassword))
            if (res.isSuccessful) {
                return@withContext Result.Success("Password reset successfully. You can now sign in.")
            }
        } catch (e: Exception) {
            // Fall back
        }

        // Mock update
        val account = MockDataProvider.accounts.find { it.email.equals(email, ignoreCase = true) }
        if (account != null) {
            val idx = MockDataProvider.accounts.indexOf(account)
            MockDataProvider.accounts[idx] = account.copy(passwordHash = newPassword)
        }

        Result.Success("Password reset successfully. Please sign in with your new password.")
    }

    fun logout() {
        tokenManager.clear()
    }

    fun getSavedRole(): Role? = tokenManager.getRole()
    fun isLoggedIn(): Boolean = tokenManager.getToken() != null
}
