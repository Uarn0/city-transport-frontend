package com.example.citytransport.screen.state.intent

sealed interface ProfileIntent {
    data object LoadTickets : ProfileIntent
}