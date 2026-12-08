package com.example.citytransport.data.repos

import com.example.citytransport.data.dto.StartShiftRequestDto
import com.example.citytransport.data.dto.TicketValidationDto
import com.example.citytransport.data.dto.VerifyTicketRequestDto
import com.example.citytransport.data.dvo.ScanDvo
import com.example.citytransport.data.dvo.ScanResultDvo
import com.example.citytransport.data.dvo.ShiftDvo
import com.example.citytransport.data.mapper.toDvo
import com.example.citytransport.ktor.ScanApi

class ScanRepository(private val api: ScanApi) {

    suspend fun verify(payload: String, routeId: String?, shiftId: String?): ScanResultDvo =
        api.verify(VerifyTicketRequestDto(payload, routeId, shiftId)).toDvo()

    suspend fun currentShift(): ShiftDvo? =
        runCatching { api.currentShift().toDvo() }.getOrNull()

    suspend fun startShift(routeId: String, vehicleNumber: String): ShiftDvo =
        api.startShift(StartShiftRequestDto(routeId, vehicleNumber)).toDvo()

    suspend fun endShift(): ShiftDvo = api.endShift().toDvo()
    suspend fun myScans(): List<ScanDvo> =
        runCatching { api.myScans().map { it.toDvo() } }.getOrDefault(emptyList())
}