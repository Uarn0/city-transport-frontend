package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.repos.AuthRepository
import com.example.citytransport.screen.state.AuthState
import com.example.citytransport.screen.state.intent.AuthIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(
        AuthState(
            email = authRepo.savedEmail(),
            password = authRepo.savedPassword()
        )
    )

    val state = _state.asStateFlow()

    fun handleIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.EmailChanged ->
                _state.update { it.copy(email = intent.value, error = null) }
            is AuthIntent.PasswordChanged ->
                _state.update { it.copy(password = intent.value, error = null) }
            is AuthIntent.FullNameChanged ->
                _state.update { it.copy(fullName = intent.value, error = null) }
            AuthIntent.ToggleMode ->
                _state.update { it.copy(isRegisterMode = !it.isRegisterMode, error = null) }
            AuthIntent.Submit -> submit()
        }
    }

    private fun submit() {
        val s = _state.value
        if (s.email.isBlank() || s.password.isBlank()) {
            _state.update { it.copy(error = "Заповніть email і пароль") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val user = if (s.isRegisterMode) {
                    authRepo.register(s.email, s.fullName, s.password)
                } else {
                    authRepo.login(s.email, s.password)
                }
                _state.update { it.copy(isLoading = false, user = user) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Не вдалося увійти")
                }
            }
        }
    }
}