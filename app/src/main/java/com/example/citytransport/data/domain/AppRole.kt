package com.example.citytransport.data.domain

enum class AppRole { PASSENGER, CONTROLLER, ADMIN, UNKNOWN }

fun roleOf(raw: String): AppRole = when (raw.lowercase()) {
    "passenger", "user" -> AppRole.PASSENGER
    "controller", "driver", "inspector" -> AppRole.CONTROLLER
    "admin", "carrier" -> AppRole.ADMIN
    else -> AppRole.UNKNOWN
}