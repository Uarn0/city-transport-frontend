package com.example.citytransport.data.dvo

data class TariffDvo(
    val id: String,
    val name: String,
    val price: Double,
    val durationMinutes: Long
)