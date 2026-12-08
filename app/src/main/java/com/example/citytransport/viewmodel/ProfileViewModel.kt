package com.example.citytransport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citytransport.data.ProfileListItem
import com.example.citytransport.data.domain.AppRole
import com.example.citytransport.data.domain.roleOf
import com.example.citytransport.data.dvo.ScanDvo
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.repos.AuthRepository
import com.example.citytransport.data.repos.CardRepository
import com.example.citytransport.data.repos.ScanRepository
import com.example.citytransport.data.repos.TicketRepository
import com.example.citytransport.ktor.serverMessage
import com.example.citytransport.screen.state.ProfileState
import com.example.citytransport.screen.state.intent.ProfileIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val ticketRepo: TicketRepository,
    private val cardRepo: CardRepository,
    private val authRepo: AuthRepository,
    private val scanRepo: ScanRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    private val remoteTickets = MutableStateFlow<List<TicketDvo>>(emptyList())
    private val remoteScans = MutableStateFlow<List<ScanDvo>>(emptyList())
    private val currentRole = MutableStateFlow(AppRole.UNKNOWN)

    private val role = roleOf(authRepo.currentUser()?.role ?: "")

    init {
        observeData()

        viewModelScope.launch {
            ticketRepo.observeTickets().collect { remoteTickets.value = it }
        }

        handleIntent(ProfileIntent.Refresh)
    }

    fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.Refresh -> refreshTickets()
            ProfileIntent.Logout -> logout()
        }
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                cardRepo.getAll(),
                remoteTickets,
                remoteScans,
                currentRole
            ) { cards, tickets, scans, role ->
                val isStaff = role == AppRole.CONTROLLER || role == AppRole.ADMIN
                val visibleCards = if (isStaff) emptyList() else cards

                visibleCards.map { ProfileListItem.Card(it) } +
                        tickets.map { ProfileListItem.Ticket(it) } +
                        scans.map { ProfileListItem.Scan(it) }
            }.collect { items ->
                _state.update { it.copy(items = items) }
            }
        }
    }

    private fun refreshTickets() {
        viewModelScope.launch {
            val user = authRepo.currentUser()
            val role = roleOf(user?.role ?: "")
            currentRole.value = role

            _state.update { it.copy(user = user, isLoading = true, error = null) }

            if (role == AppRole.CONTROLLER || role == AppRole.ADMIN) {
                remoteTickets.value = emptyList()
                val scans = scanRepo.myScans()
                remoteScans.value = scans
                _state.update {
                    it.copy(
                        isLoading = false,
                        scansTotal = scans.size,
                        scansSuccess = scans.count { s -> s.isSuccess },
                        scansFailed = scans.count { s -> !s.isSuccess }
                    )
                }
                return@launch
            }

            try {
                val ok = ticketRepo.refresh()
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = if (ok) null else "Немає зв'язку, показано збережені дані"
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.serverMessage() ?: "Помилка мережі")
                }
            }
        }
    }

    private fun logout() {
        authRepo.logout()
        _state.update { it.copy(loggedOut = true) }
    }
}