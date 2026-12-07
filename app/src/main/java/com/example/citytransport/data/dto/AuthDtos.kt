package com.example.citytransport.data.dto

import kotlinx.serialization.Serializable


@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
    val role: String? = null
)

@Serializable
data class RegisterRequestDto(
    val email: String,
    val fullName: String,
    val password: String,
    val role: String = "Passenger"
)

@Serializable
data class AuthResponseDto(
    val token: String,
    val userId: String,
    val email: String,
    val fullName: String,
    val role: String,
    val expiresAt: String
)