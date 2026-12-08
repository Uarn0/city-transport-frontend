package com.example.citytransport.screen.state

import com.example.citytransport.data.dvo.RouteDvo
import com.example.citytransport.data.dvo.TariffDvo
import com.example.citytransport.data.entities.CardEntity

data class PurchaseState(
    val tariffs: List<TariffDvo> = emptyList(),
    val routes: List<RouteDvo> = emptyList(),
    val cards: List<CardEntity> = emptyList(),
    val selectedTariffId: String? = null,
    val selectedRouteId: String? = null,
    val selectedCardId: Int? = null,
    val isLoading: Boolean = false,
    val isBuying: Boolean = false,
    val error: String? = null,
    val purchased: Boolean = false
) {
    val selectedTariff: TariffDvo?
        get() = tariffs.find { it.id == selectedTariffId }

    val canBuy: Boolean
        get() = selectedTariffId != null && selectedCardId != null && !isBuying
}