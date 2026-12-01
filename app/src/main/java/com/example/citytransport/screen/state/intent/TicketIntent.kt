package com.example.citytransport.screen.state.intent

sealed interface TicketIntent {
    data class SelectOption(val option: String) : TicketIntent
    data object Purchase : TicketIntent
}