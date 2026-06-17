package com.replyai.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.replyai.data.models.UserProfile
import com.replyai.data.models.UserSettings
import com.replyai.data.repository.AuthRepository

class AuthViewModel : BaseViewModel() {

    private val repository = AuthRepository()

    private val _loginSuccess = MutableLiveData(false)
    val loginSuccess: LiveData<Boolean> = _loginSuccess

    private val _registerSuccess = MutableLiveData(false)
    val registerSuccess: LiveData<Boolean> = _registerSuccess

    private val _profile = MutableLiveData<UserProfile?>()
    val profile: LiveData<UserProfile?> = _profile

    private val _settings = MutableLiveData<UserSettings?>()
    val settings: LiveData<UserSettings?> = _settings

    fun login(email: String, password: String) {
        launchWithLoading {
            repository.login(email, password)
                .onSuccess { _loginSuccess.value = true }
                .onFailure { _error.value = it.message }
        }
    }

    fun register(email: String, fullName: String, password: String, password2: String) {
        launchWithLoading {
            repository.register(email, fullName, password, password2)
                .onSuccess { _registerSuccess.value = true }
                .onFailure { _error.value = it.message }
        }
    }

    fun loadProfile() {
        launchSilent {
            repository.loadProfile()
                .onSuccess { _profile.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun loadSettings() {
        launchWithLoading {
            repository.getSettings()
                .onSuccess { _settings.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun updateSettings(tone: String, language: String) {
        launchWithLoading {
            repository.updateSettings(tone, language)
                .onSuccess { _settings.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun logout() {
        repository.logout()
    }

    fun clearEvents() {
        _loginSuccess.value = false
        _registerSuccess.value = false
        _error.value = null
    }
}
