package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.repos.TicketRepository
import com.example.citytransport.screen.state.ProfileState
import com.example.citytransport.screen.state.intent.ProfileIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val ticketRepo: TicketRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    init {
        handleIntent(ProfileIntent.LoadTickets)
    }

    fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.LoadTickets -> loadTickets()
        }
    }

    private fun loadTickets() {
        viewModelScope.launch {
            ticketRepo.getProfileWithTickets(_state.value.profileId).collect { result ->
                _state.update {
                    it.copy(
                        listOfTickets = result?.tickets ?: emptyList(),
                        pfp = result?.profile?.pfp
                    )
                }
            }
        }
    }
}