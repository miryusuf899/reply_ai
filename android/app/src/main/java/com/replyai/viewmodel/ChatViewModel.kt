package com.replyai.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.replyai.data.models.AIRequest
import com.replyai.data.models.ChatSession
import com.replyai.data.repository.ChatRepository

class ChatViewModel : BaseViewModel() {

    private val repository = ChatRepository()

    private val _sessions = MutableLiveData<List<ChatSession>>(emptyList())
    val sessions: LiveData<List<ChatSession>> = _sessions

    private val _currentSession = MutableLiveData<ChatSession?>()
    val currentSession: LiveData<ChatSession?> = _currentSession

    private val _aiResponse = MutableLiveData<AIRequest?>()
    val aiResponse: LiveData<AIRequest?> = _aiResponse

    private val _sessionCreated = MutableLiveData<ChatSession?>()
    val sessionCreated: LiveData<ChatSession?> = _sessionCreated

    fun loadSessions() {
        launchWithLoading {
            repository.getSessions()
                .onSuccess { _sessions.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun createSession(messenger: String, title: String) {
        launchWithLoading {
            repository.createSession(messenger, title)
                .onSuccess {
                    _sessionCreated.value = it
                    loadSessions()
                }
                .onFailure { _error.value = it.message }
        }
    }

    fun loadSession(uuid: String) {
        launchWithLoading {
            repository.getSession(uuid)
                .onSuccess { _currentSession.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun deleteSession(uuid: String) {
        launchSilent {
            repository.deleteSession(uuid)
                .onSuccess { loadSessions() }
                .onFailure { _error.value = it.message }
        }
    }

    fun askAI(sessionId: String, userPrompt: String, tone: String) {
        launchWithLoading {
            repository.askAI(sessionId, userPrompt, tone)
                .onSuccess {
                    _aiResponse.value = it
                    loadSession(sessionId)
                }
                .onFailure { _error.value = it.message }
        }
    }

    fun clearAiResponse() {
        _aiResponse.value = null
    }

    fun clearSessionCreated() {
        _sessionCreated.value = null
    }
}
