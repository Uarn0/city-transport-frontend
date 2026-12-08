package com.example.citytransport.data.repos

import com.example.citytransport.ktor.BalanceApi

class BalanceRepository(private val api: BalanceApi) {
    suspend fun current(): Double = api.get().balance
}