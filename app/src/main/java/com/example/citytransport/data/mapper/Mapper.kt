package com.example.citytransport.data.mapper

import com.example.citytransport.data.dto.AuthResponseDto
import com.example.citytransport.data.dto.RouteDto
import com.example.citytransport.data.dto.ShiftDto
import com.example.citytransport.data.dto.TariffDto
import com.example.citytransport.data.dto.TicketDto
import com.example.citytransport.data.dto.TicketVerificationResultDto
import com.example.citytransport.data.dvo.RouteDvo
import com.example.citytransport.data.dvo.ScanResultDvo
import com.example.citytransport.data.dvo.ShiftDvo
import com.example.citytransport.data.dvo.TariffDvo
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.dvo.TicketStatus
import com.example.citytransport.data.dvo.UserDvo

fun TariffDto.toDvo() = TariffDvo(
    id = id,
    name = name,
    price = price,
    durationMinutes = durationMinutes
)

fun AuthResponseDto.toDvo() = UserDvo(
    id = userId,
    email = email,
    fullName = fullName,
    role = role
)

fun TicketDto.toDvo() = TicketDvo(
    id = id,
    tariffName = tariffName.ifBlank { "Квиток" },
    price = price,
    routeLabel = routeNumber?.let { number ->
        routeName?.let { "№$number · $it" } ?: "№$number"
    },
    qrPayload = qrCodePayload,
    status = when (status) {
        0 -> TicketStatus.ACTIVE
        1 -> TicketStatus.USED
        2 -> TicketStatus.EXPIRED
        else -> TicketStatus.UNKNOWN
    },
    purchasedAt = formatApiDate(purchasedAt),
    validUntil = formatApiDate(validUntil),
    isActive = isActive
)

fun formatApiDate(raw: String): String {
    if (raw.length < 16) return raw
    val date = raw.substring(0, 10).split("-")
    val time = raw.substring(11, 16)
    return if (date.size == 3) "${date[2]}.${date[1]}.${date[0]} $time" else raw
}

fun RouteDto.toDvo() = RouteDvo(
    id = id,
    number = number,
    name = name,
    durationMinutes = estimatedDurationMinutes
)

fun TicketVerificationResultDto.toDvo() = ScanResultDvo(
    isValid = isValid,
    message = message.ifBlank {
        if (isValid) "Квиток дійсний" else "Квиток недійсний"
    },
    tariffName = tariffName,
    routeNumber = routeNumber,
    validUntil = validUntil?.let { formatApiDate(it) }
)

fun ShiftDto.toDvo() = ShiftDvo(
    id = id,
    routeId = routeId,
    routeLabel = "№$routeNumber · $routeName",
    vehicleNumber = vehicleNumber,
    startedAt = formatApiDate(startedAt),
    isActive = isActive
)