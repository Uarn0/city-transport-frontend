package com.example.citytransport.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.citytransport.data.repos.AuthRepository
import com.example.citytransport.data.domain.AppRole
import com.example.citytransport.data.domain.roleOf
import com.example.citytransport.screen.AddCardScreen
import com.example.citytransport.screen.HomeScreen
import com.example.citytransport.screen.LoginScreen
import com.example.citytransport.screen.ProfileScreen
import com.example.citytransport.screen.PurchaseScreen
import com.example.citytransport.screen.ScannerScreen
import com.example.citytransport.screen.ShiftScreen
import com.example.citytransport.screen.TicketInfoScreen
import com.example.citytransport.screen.TicketScreen
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.koin.compose.koinInject


private fun homeFor(role: AppRole): Screens = when (role) {
    AppRole.CONTROLLER, AppRole.ADMIN -> Screens.Scanner
    else -> Screens.Main
}

@Composable
fun NavigationApp(modifier: Modifier = Modifier) {
    val authRepo: AuthRepository = koinInject()

    var startScreen by remember { mutableStateOf<Screens?>(null) }
    var role by remember { mutableStateOf(AppRole.UNKNOWN) }

    LaunchedEffect(Unit) {
        startScreen = if (authRepo.canAutoLogin()) {
            try {
                val user = authRepo.loginWithSaved()
                role = roleOf(user.role)
                homeFor(role)
            } catch (e: Exception) {
                Screens.Login
            }
        } else {
            Screens.Login
        }
    }

    val resolved = startScreen
    if (resolved == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val backStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Screens.Main::class, Screens.Main.serializer())
                    subclass(Screens.Tickets::class, Screens.Tickets.serializer())
                    subclass(Screens.Profile::class, Screens.Profile.serializer())
                    subclass(Screens.Login::class, Screens.Login.serializer())
                    subclass(Screens.AddCard::class, Screens.AddCard.serializer())
                    subclass(Screens.Purchase::class, Screens.Purchase.serializer())
                    subclass(Screens.TicketInfo::class, Screens.TicketInfo.serializer())
                    subclass(Screens.Scanner::class, Screens.Scanner.serializer())
                    subclass(Screens.Shift::class, Screens.Shift.serializer())
                }
            }
        },
        resolved
    )

    val currentScreen = backStack.lastOrNull()
    val showBottomBar = currentScreen !is Screens.Login &&
            currentScreen !is Screens.AddCard &&
            currentScreen !is Screens.Purchase

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavBar(
                    items = AppDestinations.forRole(role),
                    selectedKey = currentScreen,
                    onSelectedKey = { screen ->
                        backStack.clear()
                        backStack.add(screen)
                    }
                )
            }
        }
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier.padding(innerPadding),
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {

                entry<Screens.Login> {
                    LoginScreen(
                        onLoggedIn = {
                            role = roleOf(authRepo.currentUser()?.role ?: "")
                            backStack.clear()
                            backStack.add(homeFor(role))
                        }
                    )
                }

                // --- пасажир ---

                entry<Screens.Main> {
                    HomeScreen(
                        onAddCard = { backStack.add(Screens.AddCard) },
                        onOpenTicket = { id -> backStack.add(Screens.TicketInfo(id)) }
                    )
                }

                entry<Screens.Tickets> {
                    TicketScreen(onCheckout = { tariffId -> backStack.add(Screens.Purchase(tariffId)) })
                }

                entry<Screens.Purchase> { key ->
                    PurchaseScreen(
                        tariffId = key.tariffId,
                        onBack = { backStack.removeLastOrNull() },
                        onPurchaseDone = { backStack.removeLastOrNull() }
                    )
                }

                entry<Screens.AddCard> {
                    AddCardScreen(onDone = { backStack.removeLastOrNull() })
                }

                // --- контролер ---

                entry<Screens.Scanner> {
                    ScannerScreen()
                }

                entry<Screens.Shift> {
                    ShiftScreen()
                }

                // --- спільне ---

                entry<Screens.Profile> {
                    ProfileScreen(
                        onLoggedOut = {
                            role = AppRole.UNKNOWN
                            backStack.clear()
                            backStack.add(Screens.Login)
                        },
                        onOpenTicket = { id -> backStack.add(Screens.TicketInfo(id)) }
                    )
                }

                entry<Screens.TicketInfo> { key ->
                    TicketInfoScreen(
                        ticketId = key.ticketId,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
            }
        )
    }
}