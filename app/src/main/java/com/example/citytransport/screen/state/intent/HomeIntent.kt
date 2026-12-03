package com.example.citytransport.screen.state.intent

import com.example.citytransport.data.entities.CardEntity

sealed interface HomeIntent {
    data class AddCard(val card: CardEntity) : HomeIntent
    data class DeleteCard(val card: CardEntity) : HomeIntent

    data object AddMoney : HomeIntent

//    data class BuyTicket(val ticketInfo: TicketEntity) : HomeIntent

//    data class
    data class UpdateCard(val card: CardEntity) : HomeIntent
    data object LoadCards : HomeIntent
}