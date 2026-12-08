package com.example.citytransport.ktor

import com.example.citytransport.data.dto.ApiErrorDto
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse

private suspend fun readMessage(response: HttpResponse): String? =
    runCatching { response.body<ApiErrorDto>() }.getOrNull()
        ?.let { err -> err.message ?: err.detail ?: err.title }

suspend fun Throwable.serverMessage(): String? = when (this) {
    is ClientRequestException -> readMessage(response) ?: when (response.status.value) {
        401 -> "Сесія застаріла, увійдіть заново"
        403 -> "Недостатньо прав"
        404 -> "Не знайдено"
        else -> "Помилка запиту (${response.status.value})"
    }
    is ServerResponseException -> readMessage(response)
        ?: "Помилка сервера (${response.status.value})"
    else -> null
}