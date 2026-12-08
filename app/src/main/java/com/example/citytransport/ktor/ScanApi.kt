package com.example.citytransport.ktor

import com.example.citytransport.data.dto.ShiftDto
import com.example.citytransport.data.dto.StartShiftRequestDto
import com.example.citytransport.data.dto.TicketValidationDto
import com.example.citytransport.data.dto.TicketVerificationResultDto
import com.example.citytransport.data.dto.VerifyTicketRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class ScanApi(private val client: HttpClient) {

    suspend fun verify(request: VerifyTicketRequestDto): TicketVerificationResultDto =
        client.post("/api/Tickets/verify") { setBody(request) }.body()

    suspend fun currentShift(): ShiftDto =
        client.get("/api/v1/Shifts/current").body()

    suspend fun startShift(request: StartShiftRequestDto): ShiftDto =
        client.post("/api/v1/Shifts/start") { setBody(request) }.body()

    suspend fun endShift(): ShiftDto =
        client.post("/api/v1/Shifts/end").body()

    suspend fun myScans(): List<TicketValidationDto> =
        client.get("/api/Tickets/scans/my").body()
}