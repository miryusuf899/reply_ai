package com.replyai.data.api

object ApiErrorParser {

    fun parse(body: String?): String {
        if (body.isNullOrBlank()) return "Request failed"
        return try {
            val fieldErrors = Regex(""""(\w+)"\s*:\s*\["([^"]+)"/""").findAll(body)
                .map { "${it.groupValues[1]}: ${it.groupValues[2]}" }
                .joinToString("; ")
            if (fieldErrors.isNotBlank()) return fieldErrors
            val detail = Regex(""""detail"\s*:\s*"([^"]+)"""").find(body)?.groupValues?.get(1)
            detail ?: body.take(200)
        } catch (_: Exception) {
            body.take(200)
        }
    }
}
