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
        val user = response.toDvo()
        tokenStorage.save(response.token, user, email, password)
        return user
    }

    suspend fun register(email: String, fullName: String, password: String): UserDvo {
        val response = api.register(RegisterRequestDto(email, fullName, password))
        val user = response.toDvo()
        tokenStorage.save(response.token, user, email, password)
        return user
    }
    fun canAutoLogin(): Boolean =
        tokenStorage.autoLoginAllowed() &&
                tokenStorage.savedEmail().isNotBlank() &&
                tokenStorage.savedPassword().isNotBlank()

    suspend fun loginWithSaved(): UserDvo =
        login(tokenStorage.savedEmail(), tokenStorage.savedPassword())
    fun savedEmail() = tokenStorage.savedEmail()
    fun savedPassword() = tokenStorage.savedPassword()

    fun currentUser(): UserDvo? = tokenStorage.currentUser()
    fun logout() = tokenStorage.clearSession()
    fun isLoggedIn(): Boolean = tokenStorage.current() != null
}