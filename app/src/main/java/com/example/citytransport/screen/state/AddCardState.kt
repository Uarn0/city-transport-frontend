package com.example.citytransport.screen.state

data class AddCardState(
    val number: String = "",
    val expiry: String = "",
    val cvv: String = "",
    val error: String? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false
)