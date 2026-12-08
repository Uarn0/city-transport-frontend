package com.example.citytransport.screen.state.intent

sealed interface AddCardIntent {
    data class NumberChanged(val value: String) : AddCardIntent
    data class ExpiryChanged(val value: String) : AddCardIntent
    data class CvvChanged(val value: String) : AddCardIntent
    data object Save : AddCardIntent
}