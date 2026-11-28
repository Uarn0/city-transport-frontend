package com.example.citytransport.screen.state.intent

sealed interface TicketIntent {
    data class SelectedTicket(val id: Int) : TicketIntent
    data object LoadTickets : TicketIntent
    data object BuySelected : TicketIntent
}