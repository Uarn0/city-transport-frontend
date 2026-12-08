package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.data.repos.CardRepository
import com.example.citytransport.screen.state.AddCardState
import com.example.citytransport.screen.state.intent.AddCardIntent
import com.example.citytransport.ui.theme.cardGradients
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddCardViewModel(
    private val cardRepo: CardRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AddCardState())
    val state = _state.asStateFlow()

    fun handleIntent(intent: AddCardIntent) {
        when (intent) {
            is AddCardIntent.NumberChanged ->
                _state.update {
                    it.copy(
                        number = intent.value.filter(Char::isDigit).take(16),
                        error = null
                    )
                }

            is AddCardIntent.ExpiryChanged ->
                _state.update { it.copy(expiry = formatExpiry(intent.value), error = null) }

            is AddCardIntent.CvvChanged ->
                _state.update {
                    it.copy(
                        cvv = intent.value.filter(Char::isDigit).take(3),
                        error = null
                    )
                }

            AddCardIntent.Save -> save()
        }
    }

    private fun formatExpiry(raw: String): String {
        val digits = raw.filter(Char::isDigit).take(4)
        return if (digits.length <= 2) digits else "${digits.take(2)}/${digits.drop(2)}"
    }

    private fun save() {
        val s = _state.value

        val month = s.expiry.substringBefore("/").toIntOrNull()
        val year = s.expiry.substringAfter("/", "").toIntOrNull()
        val currentYear = java.util.Calendar.getInstance()
            .get(java.util.Calendar.YEAR) % 100
        val problem = when {
            s.number.length != 16 -> "Номер картки має містити 16 цифр"
            month == null || month !in 1..12 -> "Місяць має бути від 01 до 12"
            year == null -> "Вкажіть рік у форматі РР"
            year < currentYear -> "Термін дії картки минув"
            s.cvv.length != 3 -> "CVV має містити 3 цифри"
            else -> null
        }
        if (problem != null) {
            _state.update { it.copy(error = problem) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            val gradient = cardGradients.random()
            cardRepo.insert(
                CardEntity(
                    number = s.number.takeLast(4).toInt(),
                    cvv = 0,
                    month = month!!,
                    year = year!!,
                    colorStart = gradient.first.value.toLong(),
                    colorEnd = gradient.second.value.toLong()
                )
            )
            _state.update { it.copy(isSaving = false, saved = true) }
        }
    }
}