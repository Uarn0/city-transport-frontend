package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.data.repos.BalanceRepository
import com.example.citytransport.data.repos.CardRepository
import com.example.citytransport.data.repos.TicketRepository
import com.example.citytransport.screen.state.HomeState
import com.example.citytransport.screen.state.intent.HomeIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val cardRepo: CardRepository,
    private val ticketRepo: TicketRepository,
    private val balanceRepo: BalanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    init {
        handleIntent(HomeIntent.LoadCards)
        viewModelScope.launch {
            ticketRepo.observeTickets().collect { list ->
                _state.update { s -> s.copy(activeTicket = list.firstOrNull { it.isActive }) }
            }
        }

        refreshBalance()
        refreshTicket()

    }

    fun refreshBalance() {
        viewModelScope.launch {
            runCatching { balanceRepo.current() }
                .onSuccess { value -> _state.update { it.copy(balance = value) } }
        }
    }

    fun refreshTicket() {
        viewModelScope.launch { ticketRepo.refresh() }
    }


    fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadCards -> loadCards()
            is HomeIntent.AddCard -> addCard(intent.card)
            is HomeIntent.DeleteCard -> deleteCard(intent.card)
            is HomeIntent.UpdateCard -> updateCard(intent.card)
            HomeIntent.AddMoney -> Unit
        }
    }

    private fun loadCards() {
        viewModelScope.launch {
            cardRepo.getAll().collect { cards ->
                _state.update { it.copy(cards = cards) }
            }
        }
    }

    private fun addCard(card: CardEntity){
        viewModelScope.launch {
            cardRepo.insert(card)
        }
    }
    private fun updateCard(card: CardEntity) {
        viewModelScope.launch {
            cardRepo.update(card)
        }
    }
    private fun deleteCard(card: CardEntity){
        viewModelScope.launch {
            cardRepo.deleteCard(card)
        }
    }
}