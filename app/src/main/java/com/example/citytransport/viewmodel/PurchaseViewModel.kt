package com.example.citytransport.viewmodel

import android.R.id.message
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.dto.ApiErrorDto
import com.example.citytransport.data.repos.CardRepository
import com.example.citytransport.data.repos.PurchaseRepository
import com.example.citytransport.data.repos.RouteRepository
import com.example.citytransport.data.repos.TariffRepository
import com.example.citytransport.screen.state.PurchaseState
import com.example.citytransport.screen.state.intent.PurchaseIntent
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PurchaseViewModel(
    private val tariffRepo: TariffRepository,
    private val routeRepo: RouteRepository,
    private val purchaseRepo: PurchaseRepository,
    private val cardRepo: CardRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(PurchaseState())
    val state = _state.asStateFlow()

    init {
        observeCards()
        handleIntent(PurchaseIntent.Load)
    }

    fun handleIntent(intent: PurchaseIntent) {
        when (intent) {
            PurchaseIntent.Load -> load()
            is PurchaseIntent.SelectTariff ->
                _state.update { it.copy(selectedTariffId = intent.id) }

            is PurchaseIntent.SelectRoute ->
                _state.update { it.copy(selectedRouteId = intent.id) }

            is PurchaseIntent.SelectCard ->
                _state.update { it.copy(selectedCardId = intent.id) }

            PurchaseIntent.Buy -> buy()
//            PurchaseIntent.ClearPayment ->
//                _state.update { it.copy(paymentUrl = null) }

            is PurchaseIntent.Init -> {
                _state.update { it.copy(selectedTariffId = intent.tariffId) }
                load()
            }
        }
    }

    private fun observeCards() {
        viewModelScope.launch {
            cardRepo.getAll().collect { cards ->
                _state.update { s ->
                    s.copy(
                        cards = cards,
                        selectedCardId = s.selectedCardId ?: cards.firstOrNull()?.id
                    )
                }
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val tariffs = tariffRepo.getActive()
                val routes = routeRepo.getAll()
                _state.update {
                    it.copy(
                        isLoading = false,
                        tariffs = tariffs,
                        routes = routes,
                        selectedTariffId = it.selectedTariffId ?: tariffs.firstOrNull()?.id
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun buy() {
        val s = _state.value
        val tariffId = s.selectedTariffId ?: return
        viewModelScope.launch {
            _state.update { it.copy(isBuying = true, error = null) }
            try {
                purchaseRepo.buy(tariffId, s.selectedRouteId)
                _state.update { it.copy(isBuying = false, purchased = true) }
            } catch (e: Exception) {
                val serverMessage = (e as? ClientRequestException)
                    ?.let { runCatching { it.response.body<ApiErrorDto>() }.getOrNull() }
                    ?.run { message ?: detail ?: title }

                _state.update {
                    it.copy(isBuying = false, error = serverMessage ?: "Помилка мережі")
                }
            }
        }
    }
}