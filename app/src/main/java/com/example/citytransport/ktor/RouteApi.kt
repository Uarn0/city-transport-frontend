package com.example.citytransport.ktor

import com.example.citytransport.data.dto.RouteDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class RouteApi(private val client: HttpClient) {
    suspend fun getAll(): List<RouteDto> = client.get("/api/v1/Routes").body()
}