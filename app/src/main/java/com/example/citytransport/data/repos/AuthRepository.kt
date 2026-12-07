package com.example.citytransport.data.repos

import com.example.citytransport.data.dto.LoginRequestDto
import com.example.citytransport.data.dto.RegisterRequestDto
import com.example.citytransport.data.dvo.UserDvo
import com.example.citytransport.data.mapper.toDvo
import com.example.citytransport.ktor.AuthApi
import com.example.citytransport.ktor.TokenStorage


class AuthRepository(
    private val api: AuthApi,
    private val tokenStorage: TokenStorage
) {
    suspend fun login(email: String, password: String): UserDvo {
        val response = api.login(LoginRequestDto(email, password))
        tokenStorage.save(response.token)
        return response.toDvo()
    }
    suspend fun loginAsTestUser(): UserDvo {
        val response = api.getTestToken()
        tokenStorage.save(response.token)
        return response.toDvo()
    }
    suspend fun register(email: String, fullName: String, password: String): UserDvo {
        val response = api.register(RegisterRequestDto(email, fullName, password))
        tokenStorage.save(response.token)
        return response.toDvo()
    }

    fun logout() = tokenStorage.clear()

    fun isLoggedIn(): Boolean = tokenStorage.current() != null
}