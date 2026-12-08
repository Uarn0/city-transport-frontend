package com.example.citytransport.data.dvo
enum class ScanReason { VALID, ALREADY_USED, EXPIRED, INVALID_CODE, OTHER }

data class ScanResultDvo(
    val isValid: Boolean,
    val message: String,
    val tariffName: String?,
    val routeNumber: String?,
    val validUntil: String?
)

data class ShiftDvo(
    val id: String,
    val routeId: String,
    val routeLabel: String,
    val vehicleNumber: String,
    val startedAt: String,
    val endedAt: String?,
    val isActive: Boolean
)

data class ScanDvo(
    val id: String,
    val shiftId: String?,
    val routeLabel: String?,
    val scannedAt: String,
    val scannedAtRaw: String,
    val isSuccess: Boolean,
    val reason: ScanReason,
    val message: String
)