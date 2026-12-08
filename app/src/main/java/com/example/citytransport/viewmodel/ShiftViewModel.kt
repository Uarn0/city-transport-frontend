package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.repos.RouteRepository
import com.example.citytransport.data.repos.ScanRepository
import com.example.citytransport.ktor.serverMessage
import com.example.citytransport.screen.state.ShiftState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ShiftViewModel(
    private val scanRepo: ScanRepository,
    private val routeRepo: RouteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ShiftState())
    val state = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val routes = routeRepo.getAll()
                val shift = scanRepo.currentShift()
                _state.update {
                    it.copy(
                        isLoading = false,
                        routes = routes,
                        shift = shift,
                        selectedRouteId = it.selectedRouteId ?: routes.firstOrNull()?.id
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.serverMessage() ?: "Помилка мережі")
                }
            }
        }
    }

    fun selectRoute(id: String) = _state.update { it.copy(selectedRouteId = id) }

    fun setVehicle(value: String) = _state.update { it.copy(vehicleNumber = value) }

    fun startShift() {
        val s = _state.value
        val routeId = s.selectedRouteId ?: return

        if (s.vehicleNumber.isBlank()) {
            _state.update { it.copy(error = "Вкажіть номер транспорту") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, error = null) }
            try {
                val shift = scanRepo.startShift(routeId, s.vehicleNumber.trim())
                _state.update { it.copy(isBusy = false, shift = shift) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isBusy = false, error = e.serverMessage() ?: "Не вдалося відкрити зміну")
                }
            }
        }
    }

    fun endShift() {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, error = null) }
            try {
                scanRepo.endShift()
                _state.update { it.copy(isBusy = false, shift = null, vehicleNumber = "") }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isBusy = false, error = e.serverMessage() ?: "Не вдалося закрити зміну")
                }
            }
        }
    }
}