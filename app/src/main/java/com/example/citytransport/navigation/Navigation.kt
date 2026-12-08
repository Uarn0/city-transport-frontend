package com.example.citytransport.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.citytransport.data.domain.AppRole
import com.example.citytransport.data.domain.roleOf
import com.example.citytransport.data.repos.AuthRepository
import com.example.citytransport.screen.AddCardScreen
import com.example.citytransport.screen.HomeScreen
import com.example.citytransport.screen.LoginScreen
import com.example.citytransport.screen.ProfileScreen
import com.example.citytransport.screen.PurchaseScreen
import com.example.citytransport.screen.ScannerScreen
import com.example.citytransport.screen.ShiftScreen
import com.example.citytransport.screen.TicketInfoScreen
import com.example.citytransport.screen.TicketScreen
import io.ktor.client.plugins.ClientRequestException
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.koin.compose.koinInject
import kotlin.time.Duration.Companion.milliseconds

private data class Session(
    val id: Int,
    val start: Screens,
    val role: AppRole
)

private fun homeFor(role: AppRole): Screens = when (role) {
    AppRole.CONTROLLER, AppRole.ADMIN -> Screens.Scanner
    else -> Screens.Main
}

@Composable
fun NavigationApp(modifier: Modifier = Modifier) {
    val authRepo: AuthRepository = koinInject()
    val storeOwner = LocalViewModelStoreOwner.current

    var session by remember { mutableStateOf<Session?>(null) }

    LaunchedEffect(Unit) {
        session = if (!authRepo.canAutoLogin()) {
            Session(0, Screens.Login, AppRole.UNKNOWN)
        } else {
            var result: Session? = null

            repeat(3) { attempt ->
                if (result != null) return@repeat
                try {
                    val user = authRepo.loginWithSaved()
                    val role = roleOf(user.role)
                    result = Session(0, homeFor(role), role)
                } catch (e: ClientRequestException) {
                    android.util.Log.w("AUTOLOGIN", "rejected: ${e.response.status}")
                    result = Session(0, Screens.Login, AppRole.UNKNOWN)
                } catch (e: Exception) {
                    android.util.Log.w("AUTOLOGIN", "attempt ${attempt + 1} failed: ${e.message}")
                    kotlinx.coroutines.delay(1500.milliseconds)
                }
            }

            result ?: Session(0, Screens.Login, AppRole.UNKNOWN)
        }
    }

    val current = session
    if (current == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val switchSession: (Screens, AppRole) -> Unit = { start, role ->
        storeOwner?.viewModelStore?.clear()
        session = Session(current.id + 1, start, role)
    }

    key(current.id) {
        AppContent(
            modifier = modifier,
            start = current.start,
            role = current.role,
            authRepo = authRepo,
            onSwitchSession = switchSession
        )
    }
}

@Composable
private fun AppContent(
    modifier: Modifier,
    start: Screens,
    role: AppRole,
    authRepo: AuthRepository,
    onSwitchSession: (Screens, AppRole) -> Unit
) {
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
        start
    )

    val currentScreen = backStack.lastOrNull()
    val showBottomBar = currentScreen !is Screens.Login &&
            currentScreen !is Screens.AddCard &&
            currentScreen !is Screens.Purchase

    Scaffold(
        modifier = modifier,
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
                            val newRole = roleOf(authRepo.currentUser()?.role ?: "")
                            onSwitchSession(homeFor(newRole), newRole)
                        }
                    )
                }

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

                entry<Screens.Scanner> { ScannerScreen() }

                entry<Screens.Shift> { ShiftScreen() }

                entry<Screens.Profile> {
                    ProfileScreen(
                        onLoggedOut = { onSwitchSession(Screens.Login, AppRole.UNKNOWN) },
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