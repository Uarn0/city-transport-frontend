package com.example.citytransport.ktor

import com.example.citytransport.data.dto.CreatePurchaseRequestDto
import com.example.citytransport.data.dto.CreatePurchaseResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class PurchaseApi(private val client: HttpClient) {
    suspend fun createPurchase(
        request: CreatePurchaseRequestDto
    ): CreatePurchaseResponseDto =
        client.post("/api/Purchases/pay") {
            setBody(request)
        }.body()
}