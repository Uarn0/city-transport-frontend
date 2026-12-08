package com.example.citytransport.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RouteDto(
    val id: String,
    val number: String = "",
    val name: String = "",
    val estimatedDurationMinutes: Int = 0
)