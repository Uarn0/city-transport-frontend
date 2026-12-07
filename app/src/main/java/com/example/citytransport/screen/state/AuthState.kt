package com.example.citytransport.screen.state

import com.example.citytransport.data.dvo.UserDvo


data class AuthState(
    val email: String = "",
    val password: String = "",
    val fullName: String = "",
    val isRegisterMode: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val user: UserDvo? = null
)