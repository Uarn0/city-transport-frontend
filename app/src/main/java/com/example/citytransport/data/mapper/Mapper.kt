package com.example.citytransport.data.mapper

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.citytransport.data.dto.AuthResponseDto
import com.example.citytransport.data.dto.RouteDto
import com.example.citytransport.data.dto.ShiftDto
import com.example.citytransport.data.dto.TariffDto
import com.example.citytransport.data.dto.TicketDto
import com.example.citytransport.data.dto.TicketValidationDto
import com.example.citytransport.data.dto.TicketVerificationResultDto
import com.example.citytransport.data.dvo.RouteDvo
import com.example.citytransport.data.dvo.ScanDvo
import com.example.citytransport.data.dvo.ScanReason
import com.example.citytransport.data.dvo.ScanResultDvo
import com.example.citytransport.data.dvo.ShiftDvo
import com.example.citytransport.data.dvo.TariffDvo
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.dvo.TicketStatus
import com.example.citytransport.data.dvo.UserDvo
import com.example.citytransport.data.entities.TicketEntity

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
    endedAt = endedAt?.let { formatApiDate(it) },
    isActive = isActive
)

private fun classifyScan(isSuccess: Boolean, message: String): ScanReason = when {
    isSuccess -> ScanReason.VALID
    message.contains("вже був використаний", ignoreCase = true) -> ScanReason.ALREADY_USED
    message.contains("Термін дії", ignoreCase = true) -> ScanReason.EXPIRED
    message.contains("підроблений", ignoreCase = true) -> ScanReason.INVALID_CODE
    message.contains("Некоректний ідентифікатор", ignoreCase = true) -> ScanReason.INVALID_CODE
    message.contains("не знайдено", ignoreCase = true) -> ScanReason.INVALID_CODE
    else -> ScanReason.OTHER
}

fun TicketValidationDto.toDvo() = ScanDvo(
    id = id,
    shiftId = shiftId,
    routeLabel = routeNumber?.let { n -> routeName?.let { "№$n · $it" } ?: "№$n" },
    scannedAt = formatApiDate(scannedAt),
    scannedAtRaw = scannedAt,
    isSuccess = isSuccess,
    reason = classifyScan(isSuccess, message),
    message = message.ifBlank {
        if (isSuccess) "Квиток дійсний" else "Квиток відхилено"
    }
)

fun TicketDto.toEntity(userId: String) = TicketEntity(
    id = id,
    userId = userId,
    tariffName = tariffName.ifBlank { "Квиток" },
    price = price,
    routeLabel = routeNumber?.let { n -> routeName?.let { "№$n · $it" } ?: "№$n" },
    qrPayload = qrCodePayload,
    status = status,
    purchasedAt = purchasedAt,
    validUntil = validUntil
)

private fun utcParser() = java.text.SimpleDateFormat(
    "yyyy-MM-dd'T'HH:mm:ss",
    java.util.Locale.US
).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }

fun parseApiDate(raw: String): java.util.Date? =
    runCatching { utcParser().parse(raw.take(19)) }.getOrNull()

fun TicketEntity.toDvo(): TicketDvo {
    val until = parseApiDate(validUntil)
    val stillValid = until != null && until.after(java.util.Date())

    return TicketDvo(
        id = id,
        tariffName = tariffName,
        price = price,
        routeLabel = routeLabel,
        qrPayload = qrPayload,
        status = when (status) {
            1 -> TicketStatus.USED
            2 -> TicketStatus.EXPIRED
            0 if !stillValid -> TicketStatus.EXPIRED
            0 -> TicketStatus.ACTIVE
            else -> TicketStatus.UNKNOWN
        },
        purchasedAt = formatApiDate(purchasedAt),
        validUntil = formatApiDate(validUntil),
        isActive = status == 0 && stillValid
    )
}