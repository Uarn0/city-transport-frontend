package com.example.citytransport.data.dvo

enum class TicketStatus { ACTIVE, USED, EXPIRED, UNKNOWN }

data class TicketDvo(
    val id: String,
    val tariffName: String,
    val price: Double,
    val routeLabel: String?,
    val qrPayload: String,
    val status: TicketStatus,
    val purchasedAt: String,
    val validUntil: String,
    val isActive: Boolean
)