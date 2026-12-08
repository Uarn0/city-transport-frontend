package com.example.citytransport.ktor

import com.example.citytransport.data.dto.BalanceDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class BalanceApi(private val client: HttpClient) {
    suspend fun get(): BalanceDto = client.get("/api/Balance").body()
}