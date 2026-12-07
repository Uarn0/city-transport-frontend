package com.example.citytransport.ktor

import com.example.citytransport.data.dto.AuthResponseDto
import com.example.citytransport.data.dto.LoginRequestDto
import com.example.citytransport.data.dto.RegisterRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class AuthApi(private val client: HttpClient) {

    suspend fun login(request: LoginRequestDto): AuthResponseDto =
        client.post("/api/Auth/login") { setBody(request) }.body()

    suspend fun getTestToken(role: String = "Passenger"): AuthResponseDto =
        client.get("/api/Auth/test-token") {
            parameter("role", role)
        }.body()

    suspend fun register(request: RegisterRequestDto): AuthResponseDto =
        client.post("/api/Auth/register") { setBody(request) }.body()
}