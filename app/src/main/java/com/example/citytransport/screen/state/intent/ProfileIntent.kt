package com.example.citytransport.screen.state.intent

sealed interface ProfileIntent {
    data object Logout : ProfileIntent
    data object Refresh : ProfileIntent
}