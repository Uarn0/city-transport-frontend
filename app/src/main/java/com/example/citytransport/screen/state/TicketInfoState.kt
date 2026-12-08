package com.example.citytransport.screen.state

import com.example.citytransport.data.dvo.TicketDvo

data class TicketInfoState(
    val ticket: TicketDvo? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)