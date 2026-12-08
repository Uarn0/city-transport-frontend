package com.example.citytransport.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class VerifyTicketRequestDto(
    val encryptedPayload: String,
    val routeId: String? = null,
    val shiftId: String? = null
)

@Serializable
data class TicketVerificationResultDto(
    val isValid: Boolean = false,
    val message: String = "",
    val ticketId: String? = null,
    val tariffName: String? = null,
    val routeNumber: String? = null,
    val status: String? = null,
    val validUntil: String? = null
)

@Serializable
data class TicketValidationDto(
    val id: String = "",
    val ticketId: String? = null,
    val shiftId: String? = null,
    val routeNumber: String? = null,
    val routeName: String? = null,
    val scannedAt: String = "",
    val isSuccess: Boolean = false,
    val message: String = ""
)

@Serializable
data class ShiftDto(
    val id: String = "",
    val routeId: String = "",
    val routeNumber: String = "",
    val routeName: String = "",
    val vehicleNumber: String = "",
    val startedAt: String = "",
    val endedAt: String? = null,
    val isActive: Boolean = false
)

@kotlinx.serialization.Serializable
data class StartShiftRequestDto(
    val routeId: String,
    val vehicleNumber: String
)