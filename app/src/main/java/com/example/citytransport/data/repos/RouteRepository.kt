package com.example.citytransport.data.repos

import com.example.citytransport.data.dvo.RouteDvo
import com.example.citytransport.data.mapper.toDvo
import com.example.citytransport.ktor.RouteApi

class RouteRepository(private val api: RouteApi) {
    suspend fun getAll(): List<RouteDvo> = api.getAll().map { it.toDvo() }
}
