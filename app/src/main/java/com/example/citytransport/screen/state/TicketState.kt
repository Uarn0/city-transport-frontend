package com.example.citytransport.screen.state

import com.example.citytransport.data.dvo.TariffDvo

data class TicketOption(
    val id: String,
    val type: Int,
    val title: String,
    val subtitle: String,
    val price: Double,
    val bonus: Double,
    val isBonusTrip: Boolean = false
)
data class TicketState(
    val tariffs: List<TariffDvo> = emptyList(),
    val selectedTariffId: String? = null,
    val ticketsCount: Int = 0,
    val activeCount: Int = 0,
    val totalSpent: Double = 0.0,
    val bonusBalance: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val selected: TariffDvo? get() = tariffs.find { it.id == selectedTariffId }
}