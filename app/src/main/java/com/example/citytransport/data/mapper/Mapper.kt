package com.example.citytransport.data.mapper

import com.example.citytransport.data.dto.AuthResponseDto
import com.example.citytransport.data.dto.TariffDto
import com.example.citytransport.data.dvo.TariffDvo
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

