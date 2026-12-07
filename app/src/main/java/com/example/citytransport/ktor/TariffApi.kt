package com.example.citytransport.ktor

import com.example.citytransport.data.dto.TariffDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class TariffApi(private val client: HttpClient) {
    suspend fun getActive(): List<TariffDto> =
        client.get("/api/v1/Tariffs/active").body()
}