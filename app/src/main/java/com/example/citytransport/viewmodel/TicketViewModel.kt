package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import com.example.citytransport.screen.state.TicketState
import com.example.citytransport.screen.state.intent.TicketIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TicketViewModel : ViewModel() {

    private val _state = MutableStateFlow(
        TicketState(options = listOf("25,00 ₴", "40,00 ₴", "Бонусна поїздка"))
            .let { it.copy(selectedOption = it.options.first()) }
    )

    val state = _state.asStateFlow()

    fun onIntent(intent: TicketIntent) {
        when (intent) {
            is TicketIntent.SelectOption ->
                _state.update { it.copy(selectedOption = intent.option) }
        }
    }
}