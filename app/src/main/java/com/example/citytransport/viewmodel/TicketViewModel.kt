package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.dvo.TariffDvo
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.entities.TicketEntity
import com.example.citytransport.data.repos.ProfileRepository
import com.example.citytransport.data.repos.TariffRepository
import com.example.citytransport.data.repos.TicketRepository
import com.example.citytransport.ktor.serverMessage
import com.example.citytransport.screen.state.TicketOption
import com.example.citytransport.screen.state.TicketState
import com.example.citytransport.screen.state.intent.TicketIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketViewModel(
    private val tariffRepo: TariffRepository,
    private val ticketRepo: TicketRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TicketState())
    val state = _state.asStateFlow()

    private var tariffs: List<TariffDvo> = emptyList()
    private var lastTickets: List<TicketDvo> = emptyList()

    init {
        viewModelScope.launch {
            ticketRepo.observeTickets().collect { applyTickets(it) }
        }
        handleIntent(TicketIntent.Load)
    }

    fun handleIntent(intent: TicketIntent) {
        when (intent) {
            TicketIntent.Load, TicketIntent.Refresh -> load()
            is TicketIntent.SelectTariff ->
                _state.update { it.copy(selectedTariffId = intent.id) }
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                tariffs = tariffRepo.getActive()
                _state.update {
                    it.copy(
                        isLoading = false,
                        tariffs = tariffs,
                        selectedTariffId = it.selectedTariffId ?: tariffs.firstOrNull()?.id
                    )
                }
                applyTickets(lastTickets)
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.serverMessage() ?: "Помилка мережі")
                }
            }

            ticketRepo.refresh()
        }
    }

    private fun applyTickets(tickets: List<TicketDvo>) {
        lastTickets = tickets

        val bonuses = tickets.sumOf { ticket ->
            val minutes = tariffs.find { it.name == ticket.tariffName }?.durationMinutes ?: 0
            if (minutes >= DAILY_THRESHOLD_MINUTES) BONUS_DAILY else BONUS_SINGLE
        }

        _state.update {
            it.copy(
                ticketsCount = tickets.size,
                activeCount = tickets.count { t -> t.isActive },
                totalSpent = tickets.sumOf { t -> t.price },
                bonusBalance = bonuses
            )
        }
    }

    companion object {
        const val DAILY_THRESHOLD_MINUTES = 600
        const val BONUS_SINGLE = 1
        const val BONUS_DAILY = 2
    }
}