package com.example.citytransport.screen.state

import com.example.citytransport.data.entities.CardEntity

data class HomeState(
    val cards: List<CardEntity> = emptyList(),
    val isLoading: Boolean = false
)
