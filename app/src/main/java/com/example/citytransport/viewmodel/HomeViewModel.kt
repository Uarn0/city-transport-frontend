package com.example.citytransport.viewmodel

import android.app.AlertDialog
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.data.repos.CardRepository
import com.example.citytransport.screen.state.HomeState
import com.example.citytransport.screen.state.intent.HomeIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.count
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val cardRepo: CardRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    init {
        handleIntent(HomeIntent.LoadCards)
    }

    fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadCards -> loadCards()
            is HomeIntent.AddCard -> addCard(intent.card)
            is HomeIntent.DeleteCard -> deleteCard(intent.id)
            HomeIntent.AddMoney -> TODO()
        }
    }

    fun loadCards() {
        viewModelScope.launch {
            cardRepo.getAll().collect { cards ->
                _state.update { it.copy(cards = cards) }
            }
        }
    }

    fun changeUi(list: List<CardEntity>) : Boolean{
        return list.count() < 3
    }

    fun addCard(card: CardEntity){
        viewModelScope.launch {
            cardRepo.insert(card)
        }
    }

    fun deleteCard(id: Int){
        viewModelScope.launch {
            cardRepo.deleteById(id)
        }
    }


}