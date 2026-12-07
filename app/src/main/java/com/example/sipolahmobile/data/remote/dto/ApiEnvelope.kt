package com.example.sipolahmobile.data.remote.dto

import com.google.gson.Gson
import retrofit2.Response

data class ApiResponse<T>(
    val status: Any? = null,
    val message: String? = null,
    val data: T? = null
)

data class ApiErrorResponse(
    val status: Any? = null,
    val message: String? = null,
    val errors: Map<String, List<String>>? = null
)

object ApiErrorParser {
    private val gson = Gson()

    fun parseMessage(response: Response<*>, fallback: String): String {
        val raw = response.errorBody()?.string().orEmpty()
        if (raw.isBlank()) return fallback
        return try {
            val parsed = gson.fromJson(raw, ApiErrorResponse::class.java)
            val firstFieldError = parsed?.errors?.values?.firstOrNull()?.firstOrNull()
            firstFieldError?.takeIf { it.isNotBlank() }
                ?: parsed?.message?.takeIf { it.isNotBlank() }
                ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
