package com.replyai.data.api

import retrofit2.Response

/**
 * Wraps a Retrofit suspend call with uniform error handling:
 *  - throws on non-2xx using [ApiErrorParser]
 *  - throws on null body
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): T {
    val response = call()
    if (!response.isSuccessful) {
        throw Exception(ApiErrorParser.parse(response.errorBody()?.string()))
    }
    return response.body() ?: throw Exception("Empty response")
}
