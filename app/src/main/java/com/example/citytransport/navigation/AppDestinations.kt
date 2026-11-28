package com.example.citytransport.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Topic
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.citytransport.ui.theme.transit_ticket

enum class AppDestinations(
    val screen: Screens,
    val label: String,
    val icon: ImageVector,
) {
    HOME(Screens.Main,"Home", Icons.Default.Topic),
    TICKETS(Screens.Tickets,"Tickets", transit_ticket),
    PROFILE(Screens.Profile,"Profile", Icons.Default.PersonOutline),
}
