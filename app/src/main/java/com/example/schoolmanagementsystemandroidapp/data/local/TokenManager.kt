package com.example.schoolmanagementsystemandroidapp.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.schoolmanagementsystemandroidapp.data.model.Role
import com.example.schoolmanagementsystemandroidapp.data.model.User

class TokenManager(context: Context) {
    private val prefs: SharedPreferences = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "secret_user_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        context.getSharedPreferences("user_prefs_fallback", Context.MODE_PRIVATE)
    }

    fun saveAuthData(token: String, userId: Int, email: String, role: Role, name: String, profileId: Int) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_EMAIL, email)
            .putString(KEY_ROLE, role.name)
            .putString(KEY_NAME, name)
            .putInt(KEY_PROFILE_ID, profileId)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun getRole(): Role? {
        val roleStr = prefs.getString(KEY_ROLE, null) ?: return null
        return try {
            Role.valueOf(roleStr)
        } catch (e: Exception) {
            null
        }
    }

    fun getName(): String = prefs.getString(KEY_NAME, "") ?: ""

    fun getProfileId(): Int = prefs.getInt(KEY_PROFILE_ID, -1)

    fun getUser(): User? {
        val id = getUserId()
        val email = getEmail()
        val role = getRole()
        if (id != -1 && email != null && role != null) {
            return User(id, email, role)
        }
        return null
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_ROLE = "user_role"
        private const val KEY_NAME = "user_name"
        private const val KEY_PROFILE_ID = "profile_id"
    }
}
