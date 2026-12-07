package com.example.citytransport.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable


@Serializable
sealed interface Screens : NavKey{

    @Serializable
    data object Main : Screens
    @Serializable
    data object Tickets: Screens
    @Serializable
    data object Profile: Screens
    @Serializable
    data object Login : Screens
}