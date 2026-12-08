package com.example.citytransport.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class TicketDto(
    val id: String,
    val orderId: String = "",
    val userId: String? = null,
    val tariffName: String = "",
    val price: Double = 0.0,
    val routeNumber: String? = null,
    val routeName: String? = null,
    val qrCodePayload: String = "",
    val status: Int = 0,
    val purchasedAt: String = "",
    val validUntil: String = "",
    val isActive: Boolean = false
)