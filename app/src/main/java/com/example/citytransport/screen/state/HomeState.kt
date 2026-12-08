package com.example.citytransport.screen.state

import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.entities.CardEntity

data class HomeState(
    val cards: List<CardEntity> = emptyList(),
    val canAddCard: Boolean = true,
    val activeTicket: TicketDvo? = null,
    val balance: Double = 0.0
)