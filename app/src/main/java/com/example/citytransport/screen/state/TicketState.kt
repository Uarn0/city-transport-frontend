package com.example.citytransport.screen.state

import com.example.citytransport.data.entities.TicketEntity

data class TicketState(
    val tickets: List<TicketEntity> = emptyList(),
    val bonus: Int = 0,
    val selectedId: Int? = null
)