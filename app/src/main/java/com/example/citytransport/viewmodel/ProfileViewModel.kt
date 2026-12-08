package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.ProfileListItem
import com.example.citytransport.data.domain.AppRole
import com.example.citytransport.data.domain.roleOf
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.repos.AuthRepository
import com.example.citytransport.data.repos.CardRepository
import com.example.citytransport.data.repos.TicketRepository
import com.example.citytransport.ktor.serverMessage
import com.example.citytransport.screen.state.ProfileState
import com.example.citytransport.screen.state.intent.ProfileIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val ticketRepo: TicketRepository,
    private val cardRepo: CardRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    private val remoteTickets = MutableStateFlow<List<TicketDvo>>(emptyList())

    private val role = roleOf(authRepo.currentUser()?.role ?: "")

    init {
        _state.update { it.copy(user = authRepo.currentUser()) }
        observeData()
        handleIntent(ProfileIntent.Refresh)
    }

    fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.Refresh -> refreshTickets()
            ProfileIntent.Logout -> logout()
        }
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(cardRepo.getAll(), remoteTickets) { cards, tickets ->
                val visibleCards = if (role == AppRole.PASSENGER) cards else emptyList()

                visibleCards.map { ProfileListItem.Card(it) } +
                        tickets.map { ProfileListItem.Ticket(it) }
            }.collect { items ->
                _state.update { it.copy(items = items) }
            }
        }
    }

    private fun refreshTickets() {
        viewModelScope.launch {
            _state.update {
                it.copy(user = authRepo.currentUser(), isLoading = true, error = null)
            }

            if (role != AppRole.PASSENGER) {
                remoteTickets.value = emptyList()
                _state.update { it.copy(isLoading = false) }
                return@launch
            }

            try {
                remoteTickets.value = ticketRepo.getMyTickets()
                _state.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.serverMessage() ?: "Помилка мережі")
                }
            }
        }
    }

    private fun logout() {
        authRepo.logout()
        _state.update { it.copy(loggedOut = true) }
    }
}