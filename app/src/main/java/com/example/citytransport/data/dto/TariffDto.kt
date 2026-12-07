package com.example.citytransport.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class TariffDto(
    val id: String,
    val name: String,
    val price: Double,
    val durationMinutes: Long,
    val isActive: Boolean,
    val routeNames: List<String> = emptyList()
)