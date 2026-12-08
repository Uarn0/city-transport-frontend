package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.repos.ScanRepository
import com.example.citytransport.ktor.serverMessage
import com.example.citytransport.screen.state.ScannerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScannerViewModel(private val repo: ScanRepository) : ViewModel() {

    private val _state = MutableStateFlow(ScannerState())
    val state = _state.asStateFlow()

    fun loadShift() {
        viewModelScope.launch {
            val shift = repo.currentShift()
            _state.update { it.copy(shift = shift) }
        }
    }

    fun verify(payload: String) {
        viewModelScope.launch {
            _state.update { it.copy(isChecking = true, error = null, result = null) }
            try {
                val shift = _state.value.shift
                val result = repo.verify(
                    payload = payload,
                    routeId = shift?.routeId,
                    shiftId = shift?.id
                )
                _state.update { it.copy(isChecking = false, result = result) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isChecking = false, error = e.serverMessage() ?: "Помилка мережі")
                }
            }
        }
    }

    fun clear() = _state.update { it.copy(result = null, error = null) }
}