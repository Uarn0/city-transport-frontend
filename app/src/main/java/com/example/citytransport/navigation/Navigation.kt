package com.example.citytransport.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.citytransport.screen.HomeScreen
import com.example.citytransport.screen.ProfileScreen
import com.example.citytransport.screen.TicketScreen
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic


@Composable
fun NavigationApp(
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(
        configuration = SavedStateConfiguration{
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Screens.Main::class, Screens.Main.serializer())
                    subclass(Screens.Tickets::class, Screens.Tickets.serializer())
                    subclass(Screens.Profile::class, Screens.Profile.serializer())
                }
            }
        },
        Screens.Main
    )

    Scaffold(
        bottomBar = {
            NavBar(
                selectedKey = backStack.lastOrNull(),
                onSelectedKey = { screen ->
                    backStack.clear()
                    backStack.add(screen)
                }
            )
        }
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier.padding(innerPadding),
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<Screens.Main>{
                    HomeScreen(modifier = modifier)
                }
                entry<Screens.Tickets>{
                    TicketScreen()
                }
                entry<Screens.Profile>{
                    ProfileScreen()
                }
            }
        )
    }
}
