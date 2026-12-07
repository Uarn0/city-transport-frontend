package com.example.citytransport.data.repos

import com.example.citytransport.data.dvo.TariffDvo
import com.example.citytransport.data.mapper.toDvo
import com.example.citytransport.ktor.TariffApi

class TariffRepository(
    private val api: TariffApi
) {
    suspend fun getActive(): List<TariffDvo> =
        api.getActive().map { it.toDvo() }
}