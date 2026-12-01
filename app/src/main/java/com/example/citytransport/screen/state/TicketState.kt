package com.example.citytransport.screen.state

data class TicketState(
    val options: List<String> = emptyList(),
    val selectedOption: String? = null
)