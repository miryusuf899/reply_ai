package com.replyai.data.repository

import com.replyai.data.api.RetrofitClient
import com.replyai.data.api.safeApiCall
import com.replyai.data.models.AIRequest
import com.replyai.data.models.AskRequest
import com.replyai.data.models.ChatSession
import com.replyai.data.models.CreateSessionRequest
import com.replyai.utils.toApiTone

class ChatRepository {

    private val api = RetrofitClient.api

    suspend fun getSessions(): Result<List<ChatSession>> = runCatching {
        safeApiCall { api.getSessions() }
    }

    suspend fun createSession(messenger: String, title: String): Result<ChatSession> = runCatching {
        safeApiCall { api.createSession(CreateSessionRequest(messenger, title)) }
    }

    suspend fun getSession(uuid: String): Result<ChatSession> = runCatching {
        safeApiCall { api.getSession(uuid) }
    }

    suspend fun deleteSession(uuid: String): Result<Unit> = runCatching {
        safeApiCall { api.deleteSession(uuid) }
    }

    suspend fun askAI(
        sessionId: String,
        userPrompt: String,
        tone: String,
        requestType: String = AskRequest.REQUEST_TYPE_REPLY_HELP
    ): Result<AIRequest> = runCatching {
        safeApiCall {
            api.askAI(
                sessionId,
                AskRequest(
                    requestType = requestType,
                    userPrompt = userPrompt,
                    tone = tone.toApiTone()
                )
            )
        }
    }
}
