package com.example.citytransport.ktor

import com.example.citytransport.data.dto.TicketDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class TicketApi(private val client: HttpClient) {

    suspend fun getMy(onlyActive: Boolean = false): List<TicketDto> =
        client.get("/api/Tickets/my") {
            parameter("onlyActive", onlyActive)
        }.body()

    suspend fun getById(id: String): TicketDto =
        client.get("/api/Tickets/$id").body()
}