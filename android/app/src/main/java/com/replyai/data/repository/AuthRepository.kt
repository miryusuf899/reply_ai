package com.replyai.data.repository

import com.replyai.data.api.RetrofitClient
import com.replyai.data.api.safeApiCall
import com.replyai.data.models.RegisterRequest
import com.replyai.data.models.UserProfile
import com.replyai.data.models.UserSettings
import com.replyai.data.models.UserSettingsUpdate
import com.replyai.utils.TokenManager

class AuthRepository {

    private val api = RetrofitClient.api
    private val tokenManager = TokenManager.getInstance()

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        val body = safeApiCall {
            api.login(mapOf("email" to email, "password" to password))
        }
        tokenManager.saveTokens(body.access, body.refresh, email)
        loadProfile()
    }

    suspend fun register(
        email: String,
        fullName: String,
        password: String,
        password2: String
    ): Result<Unit> = runCatching {
        safeApiCall {
            api.register(RegisterRequest(email, fullName, password, password2))
        }
    }

    suspend fun loadProfile(): Result<UserProfile> = runCatching {
        val profile = safeApiCall { api.getProfile() }
        tokenManager.userEmail = profile.email
        tokenManager.userName = profile.fullName
        profile
    }

    suspend fun getSettings(): Result<UserSettings> = runCatching {
        safeApiCall { api.getSettings() }
    }

    suspend fun updateSettings(tone: String?, language: String?): Result<UserSettings> = runCatching {
        safeApiCall {
            api.updateSettings(UserSettingsUpdate(defaultTone = tone, defaultLanguage = language))
        }
    }

    fun logout() {
        tokenManager.clear()
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
}
