package com.example.citytransport.screen.state.intent

sealed interface TicketIntent {
    data object Load : TicketIntent
    data class SelectTariff(val id: String) : TicketIntent
    data object Refresh : TicketIntent
}