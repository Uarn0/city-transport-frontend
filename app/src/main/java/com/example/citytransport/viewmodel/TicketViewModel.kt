package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import com.example.citytransport.screen.state.TicketOption
import com.example.citytransport.screen.state.TicketState
import com.example.citytransport.screen.state.intent.TicketIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TicketViewModel : ViewModel() {

    private val _state = MutableStateFlow(
        TicketState(
            options = listOf(
                TicketOption(
                    "single", "25,00 ₴",
                    "Одноразовий · 1 година · автобус №24", bonus = "+1,25 Б"
                ),
                TicketOption(
                    "daily", "40,00 ₴",
                    "Денний · 24 години · автобус №24", bonus = "+2,00 Б"
                ),
                TicketOption(
                    "bonus", "Бонусна поїздка",
                    "Розблокується після 10 поїздок", isBonusTrip = true
                )
            ),
            selectedOption = "single"
        )
    )


    val state = _state.asStateFlow()

    fun onIntent(intent: TicketIntent) {
        when (intent) {
            is TicketIntent.SelectOption ->
                _state.update { it.copy(selectedOption = intent.option) }

            TicketIntent.Purchase -> purchase()
        }
    }

    private fun purchase() {
        val s = _state.value
        val option = s.options.find { it.id == s.selectedOption } ?: return

        if (option.isBonusTrip) {
            if (!s.bonusUnlocked) return
            _state.update { it.copy(tripsCount = 0, selectedOption = "single") }
        } else {
            _state.update { it.copy(tripsCount = it.tripsCount + 1) }
        }

    }
}