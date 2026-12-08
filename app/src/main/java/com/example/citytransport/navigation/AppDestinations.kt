package com.example.citytransport.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Topic
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.citytransport.data.domain.AppRole
import com.example.citytransport.ui.theme.transit_ticket

enum class AppDestinations(
    val screen: Screens,
    val label: String,
    val icon: ImageVector,
    val roles: Set<AppRole>,
) {
    HOME(
        Screens.Main, "Home", Icons.Default.Topic,
        setOf(AppRole.PASSENGER)
    ),
    TICKETS(
        Screens.Tickets, "Tickets", transit_ticket,
        setOf(AppRole.PASSENGER)
    ),
    SCANNER(
        Screens.Scanner, "Scanner", Icons.Default.QrCodeScanner,
        setOf(AppRole.CONTROLLER, AppRole.ADMIN)
    ),
    SHIFT(
        Screens.Shift, "Shift", Icons.Default.Schedule,
        setOf(AppRole.CONTROLLER, AppRole.ADMIN)
    ),
    PROFILE(
        Screens.Profile, "Profile", Icons.Default.PersonOutline,
        setOf(AppRole.PASSENGER, AppRole.CONTROLLER, AppRole.ADMIN)
    );

    companion object {
        fun forRole(role: AppRole): List<AppDestinations> {
            val effective = if (role == AppRole.UNKNOWN) AppRole.PASSENGER else role
            return entries.filter { effective in it.roles }
        }
    }
}