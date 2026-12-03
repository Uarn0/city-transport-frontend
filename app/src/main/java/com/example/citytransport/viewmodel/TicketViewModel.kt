package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.entities.TicketEntity
import com.example.citytransport.data.repos.ProfileRepository
import com.example.citytransport.data.repos.TicketRepository
import com.example.citytransport.screen.state.TicketOption
import com.example.citytransport.screen.state.TicketState
import com.example.citytransport.screen.state.intent.TicketIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketViewModel(
    private val repository: TicketRepository,
    private val profileRepo: ProfileRepository

) : ViewModel() {

    private val _state = MutableStateFlow(
        TicketState(
            options = listOf(
                TicketOption(
                    "single",
                    0,
                    "25,00 ₴",
                    "Одноразовий · 1 година · автобус №24",
                    25.0,
                    1.25
                ),
                TicketOption(
                    "daily",
                    1,
                    "40,00 ₴",
                    "Денний · 24 години · автобус №24",
                    40.0,
                    2.00
                ),
                TicketOption(
                    "bonus",
                    2,
                    "Бонусна поїздка",
                    "Розблокується після 10 поїздок",
                    0.0,
                    0.0,
                    isBonusTrip = true
                )
            ), selectedOption = "single"
        )
    )


    val state = _state.asStateFlow()
    init {
        viewModelScope.launch {
            profileRepo.ensureProfile(_state.value.profileId)
        }
    }

    fun onIntent(intent: TicketIntent) {
        when (intent) {
            is TicketIntent.SelectOption -> _state.update { it.copy(selectedOption = intent.option) }

            TicketIntent.Purchase -> purchase()
        }
    }

    private fun purchase() {
        val s = _state.value
        val option = s.options.find { it.id == s.selectedOption } ?: return

        if (option.isBonusTrip && !s.bonusUnlocked) return

        if (option.isBonusTrip) {
            _state.update {
                it.copy(
                    tripsCount = 0, selectedOption = it.options.first { o -> !o.isBonusTrip }.id
                )
            }
        } else {
            _state.update { it.copy(tripsCount = it.tripsCount + 1) }
        }

        viewModelScope.launch {
            repository.insert(
                TicketEntity(
                    profileId = s.profileId,
                    type = option.type,
                    price = option.price,
                    bonus = option.bonus
                )
            )
        }
    }
}