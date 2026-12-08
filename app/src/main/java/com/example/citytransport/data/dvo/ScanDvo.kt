package com.example.citytransport.data.dvo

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
    val isActive: Boolean
)

data class ScanDvo(
    val id: String,
    val routeLabel: String?,
    val scannedAt: String,
    val isSuccess: Boolean,
    val message: String
)