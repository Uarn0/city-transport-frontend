package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.repos.TicketRepository
import com.example.citytransport.screen.state.TicketInfoState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketInfoViewModel(private val repo: TicketRepository) : ViewModel() {

    private val _state = MutableStateFlow(TicketInfoState())
    val state = _state.asStateFlow()

    fun load(ticketId: String) {
        if (_state.value.ticket?.id == ticketId) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { repo.getTicket(ticketId) }
                .onSuccess { t -> _state.update { it.copy(ticket = t, isLoading = false) } }
                .onFailure { e ->
                    _state.update {
                        it.copy(error = e.message ?: "Не вдалося завантажити квиток", isLoading = false)
                    }
                }
        }
    }
}