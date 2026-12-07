package com.example.citytransport.ktor

class TokenStorage {
    @Volatile private var token: String? = null

    fun current(): String? = token
    fun save(value: String) { token = value }
    fun clear() { token = null }
}