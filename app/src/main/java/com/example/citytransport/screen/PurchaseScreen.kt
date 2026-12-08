package com.example.citytransport.screen

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import com.example.citytransport.screen.components.SelectableRow
import com.example.citytransport.screen.components.CardSelectRow
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.screen.state.intent.PurchaseIntent
import com.example.citytransport.ui.theme.AccentGreen
import com.example.citytransport.ui.theme.ShapeBadge
import com.example.citytransport.ui.theme.ShapeMedium
import com.example.citytransport.viewmodel.PurchaseViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PurchaseScreen(
    tariffId: String,
    onBack: () -> Unit,
    onPurchaseDone: () -> Unit,
    viewModel: PurchaseViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(tariffId) {
        viewModel.handleIntent(PurchaseIntent.Init(tariffId))
    }

    LaunchedEffect(state.purchased) {
        if (state.purchased) onPurchaseDone()
    }

    Column(modifier = Modifier.fillMaxSize()) {

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Купівля квитка", style = MaterialTheme.typography.headlineSmall)
            }

            state.error?.let { msg ->
                item {
                    Text(msg, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall)
                }
            }

            item { SectionTitle("Маршрут") }
            item {
                SelectableRow(
                    selected = state.selectedRouteId == null,
                    onClick = { viewModel.handleIntent(PurchaseIntent.SelectRoute(null)) },
                    title = "Будь-який маршрут",
                    subtitle = "діє на всіх"
                )
            }
            items(state.routes, key = { "r_${it.id}" }) { route ->
                SelectableRow(
                    selected = route.id == state.selectedRouteId,
                    onClick = { viewModel.handleIntent(PurchaseIntent.SelectRoute(route.id)) },
                    title = "№${route.number} · ${route.name}",
                    subtitle = "${route.durationMinutes} хв у дорозі"
                )
            }

            item { SectionTitle("Картка оплати") }
            if (state.cards.isEmpty()) {
                item {
                    Text("Додайте картку на головному екрані",
                        color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            } else {
                items(state.cards, key = { "c_${it.id}" }) { card ->
                    CardSelectRow(
                        card = card,
                        selected = card.id == state.selectedCardId,
                        onClick = { viewModel.handleIntent(PurchaseIntent.SelectCard(card.id)) }
                    )
                }
            }
        }

        Surface(shadowElevation = 8.dp) {
            Button(
                onClick = { viewModel.handleIntent(PurchaseIntent.Buy) },
                enabled = state.canBuy,
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
                shape = ShapeMedium
            ) {
                if (state.isBuying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White
                    )
                } else {
                    Text("Оплатити %.2f ₴".format(state.selectedTariff?.price ?: 0.0))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = Color.Gray,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
fun SelectableRow(
    selected: Boolean,
    onClick: () -> Unit,
    title: String,
    subtitle: String? = null,
    trailing: String? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        shape = ShapeMedium,
        border = if (selected) BorderStroke(2.dp, AccentGreen) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFFF3F7F5) else Color.White
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                subtitle?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            trailing?.let {
                Text(it, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.width(10.dp))
            }
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = AccentGreen)
            )
        }
    }
}

@Composable
private fun CardSelectRow(card: CardEntity, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        shape = ShapeMedium,
        border = if (selected) BorderStroke(2.dp, AccentGreen) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFFF3F7F5) else Color.White
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp, 30.dp)
                    .clip(ShapeBadge)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(card.colorStart.toULong()),
                                Color(card.colorEnd.toULong())
                            )
                        )
                    )
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("**** ${card.number}", style = MaterialTheme.typography.bodyLarge)
                Text("${card.month}/${card.year}",
                    style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = AccentGreen)
            )
        }
    }
}