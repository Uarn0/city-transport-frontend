package com.example.citytransport.data.repos

import com.example.citytransport.data.dao.ShiftDao
import com.example.citytransport.data.dto.StartShiftRequestDto
import com.example.citytransport.data.dto.TicketValidationDto
import com.example.citytransport.data.dto.VerifyTicketRequestDto
import com.example.citytransport.data.dvo.ScanDvo
import com.example.citytransport.data.dvo.ScanResultDvo
import com.example.citytransport.data.dvo.ShiftDvo
import com.example.citytransport.data.entities.ShiftEntity
import com.example.citytransport.data.mapper.toDvo
import com.example.citytransport.ktor.ScanApi
import com.example.citytransport.ktor.TokenStorage

class ScanRepository(
    private val api: ScanApi,
    private val shiftDao: ShiftDao,
    private val tokenStorage: TokenStorage
) {
    private fun userId(): String = tokenStorage.currentUser()?.id ?: ""

    private suspend fun cache(shift: ShiftDvo) = shiftDao.upsert(
        ShiftEntity(
            id = shift.id,
            userId = userId(),
            routeLabel = shift.routeLabel,
            vehicleNumber = shift.vehicleNumber,
            startedAt = shift.startedAt,
            endedAt = shift.endedAt,
            isActive = shift.isActive
        )
    )

    suspend fun verify(payload: String, routeId: String?, shiftId: String?): ScanResultDvo =
        api.verify(VerifyTicketRequestDto(payload, routeId, shiftId)).toDvo()

    suspend fun currentShift(): ShiftDvo? =
        runCatching { api.currentShift().toDvo().also { cache(it) } }.getOrNull()

    suspend fun startShift(routeId: String, vehicleNumber: String): ShiftDvo =
        api.startShift(StartShiftRequestDto(routeId, vehicleNumber)).toDvo().also { cache(it) }

    suspend fun endShift(): ShiftDvo =
        api.endShift().toDvo().also { cache(it) }

    suspend fun cachedShifts(): Map<String, ShiftEntity> =
        shiftDao.allForUser(userId()).associateBy { it.id }

    suspend fun myScans(): List<ScanDvo> =
        runCatching { api.myScans().map { it.toDvo() } }.getOrDefault(emptyList())
}