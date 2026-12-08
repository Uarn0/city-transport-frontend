package com.example.citytransport.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorDto(
    val message: String? = null,
    val detail: String? = null,
    val title: String? = null
)