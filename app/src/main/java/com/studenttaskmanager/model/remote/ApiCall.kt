package com.studenttaskmanager.model.remote

import com.google.gson.JsonParseException
import com.studenttaskmanager.model.remote.dto.ApiError
import retrofit2.Response

/**
 * Wykonuje żądanie i zwraca ciało odpowiedzi albo rzuca [ApiException].
 * IOException (brak sieci) przechodzi dalej bez zmian — UI pokazuje wtedy „Brak połączenia”.
 */
suspend fun <T : Any> apiCall(request: suspend () -> Response<T>): T {
    val response = request()
    if (!response.isSuccessful) throw response.toApiException()
    return response.body() ?: throw ApiException.Unexpected(response.code(), "Empty response body")
}

/** Dla odpowiedzi bez treści (DELETE → 204). */
suspend fun apiCallNoContent(request: suspend () -> Response<Unit>) {
    val response = request()
    if (!response.isSuccessful) throw response.toApiException()
}

internal fun Response<*>.toApiException(): ApiException {
    val error = errorBody()?.use { body ->
        try {
            RetrofitClient.gson.fromJson(body.charStream(), ApiError::class.java)
        } catch (_: JsonParseException) {
            null // np. strona HTML z serwera pośredniczącego
        }
    }
    return ApiException.of(code(), error?.message ?: message().ifBlank { null }, error?.fieldErrors.orEmpty())
}
