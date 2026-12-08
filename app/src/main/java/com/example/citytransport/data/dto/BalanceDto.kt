package com.example.citytransport.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class BalanceDto(
    val userId: String = "",
    val balance: Double = 0.0,
    val currency: String = "UAH"
)