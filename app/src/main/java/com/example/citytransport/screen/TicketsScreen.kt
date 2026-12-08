package com.example.citytransport.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.screen.state.intent.TicketIntent
import com.example.citytransport.ui.theme.ShapeMedium
import com.example.citytransport.viewmodel.TicketViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TicketScreen(
    onCheckout: (String) -> Unit,
    viewModel: TicketViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.handleIntent(TicketIntent.Refresh)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                StatsCard(
                    ticketsCount = state.ticketsCount,
                    activeCount = state.activeCount,
                    totalSpent = state.totalSpent
                )
            }

            item { Text("Оберіть квиток", style = MaterialTheme.typography.titleMedium) }

            state.error?.let { msg ->
                item {
                    Text(
                        msg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (state.isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            items(state.tariffs, key = { it.id }) { tariff ->
                SelectableRow(
                    selected = tariff.id == state.selectedTariffId,
                    onClick = { viewModel.handleIntent(TicketIntent.SelectTariff(tariff.id)) },
                    title = tariff.name,
                    subtitle = "${tariff.durationMinutes} хв",
                    trailing = "%.2f ₴".format(tariff.price)
                )
            }
        }

        Surface(shadowElevation = 8.dp) {
            Button(
                onClick = { state.selectedTariffId?.let(onCheckout) },
                enabled = state.selectedTariffId != null,
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
                shape = ShapeMedium
            ) {
                Text("Оплатити %.2f ₴".format(state.selected?.price ?: 0.0))
            }
        }
    }
}