package com.example.citytransport.screen.state

import com.example.citytransport.data.entities.TicketEntity

data class ProfileState(
    val profileId: Int = 1,
    val pfp: String? = null,
    val listOfTickets: List<TicketEntity> = emptyList(),
    val isLoading: Boolean = false
)