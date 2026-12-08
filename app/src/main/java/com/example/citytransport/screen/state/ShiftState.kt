package com.example.citytransport.screen.state

import com.example.citytransport.data.dvo.RouteDvo
import com.example.citytransport.data.dvo.ShiftDvo

data class ShiftState(
    val isLoading: Boolean = false,
    val isBusy: Boolean = false,
    val shift: ShiftDvo? = null,
    val routes: List<RouteDvo> = emptyList(),
    val selectedRouteId: String? = null,
    val vehicleNumber: String = "",
    val error: String? = null
)