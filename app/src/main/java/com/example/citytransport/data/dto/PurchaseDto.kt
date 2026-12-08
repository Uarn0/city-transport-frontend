package com.example.citytransport.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreatePurchaseRequestDto(
    val tariffId: String,
    val routeId: String? = null,
    val quantity: Int = 1,
    val paymentProvider: String = "Monobank"
)

@Serializable
data class CreatePurchaseResponseDto(
    val orderId: String = "",
    val paymentUrl: String = "",
    val totalAmount: Double = 0.0,
    val status: String = "",
    val createdAt: String = ""
)