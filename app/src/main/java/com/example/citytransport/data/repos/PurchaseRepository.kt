package com.example.citytransport.data.repos

import com.example.citytransport.data.dto.CreatePurchaseRequestDto
import com.example.citytransport.data.dto.CreatePurchaseResponseDto
import com.example.citytransport.ktor.PurchaseApi

class PurchaseRepository(private val api: PurchaseApi) {
    suspend fun buy(tariffId: String, routeId: String?, quantity: Int = 1): CreatePurchaseResponseDto {
        val response = api.createPurchase(
            CreatePurchaseRequestDto(
                tariffId = tariffId,
                routeId = routeId,
                quantity = quantity
            )
        )
        android.util.Log.d("PURCHASE", "orderId=${response.orderId} status=${response.status} total=${response.totalAmount}")
        return response
    }
}