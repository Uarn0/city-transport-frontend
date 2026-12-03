package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.ProfileListItem
import com.example.citytransport.data.repos.CardRepository
import com.example.citytransport.data.repos.TicketRepository
import com.example.citytransport.screen.state.ProfileState
import com.example.citytransport.screen.state.intent.ProfileIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val ticketRepo: TicketRepository,
    private val cardRepo: CardRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    init {
        handleIntent(ProfileIntent.LoadData)
    }

    fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.LoadData -> loadData()
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                cardRepo.getAll(),
                ticketRepo.getProfileWithTickets(_state.value.profileId)
            ) { cards, profileWithTickets ->
                val tickets = profileWithTickets?.tickets ?: emptyList()

                cards.map { ProfileListItem.Card(it) } +
                        tickets.map { ProfileListItem.Ticket(it) }
            }.collect { items ->
                _state.update { it.copy(items = items) }
            }
        }
    }

}