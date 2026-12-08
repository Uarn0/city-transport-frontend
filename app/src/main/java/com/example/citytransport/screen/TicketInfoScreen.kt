package com.example.citytransport.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.screen.components.StatusBadge
import com.example.citytransport.ui.theme.generateQrBitmap
import com.example.citytransport.ui.theme.ShapeLarge
import com.example.citytransport.ui.theme.ShapeMedium
import com.example.citytransport.viewmodel.TicketInfoViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TicketInfoScreen(
    ticketId: String,
    onBack: () -> Unit,
    viewModel: TicketInfoViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(ticketId) { viewModel.load(ticketId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Text("Квиток", style = MaterialTheme.typography.headlineSmall)
        }

        Spacer(Modifier.height(12.dp))

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxWidth().padding(40.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            state.error != null -> Text(
                text = state.error!!,
                color = MaterialTheme.colorScheme.error
            )

            state.ticket != null -> TicketInfoContent(state.ticket!!)
        }
    }
}

@Composable
private fun TicketInfoContent(ticket: TicketDvo) {
    val qr = remember(ticket.qrPayload) { generateQrBitmap(ticket.qrPayload, 640) }

    Card(shape = ShapeLarge, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(ShapeMedium)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (qr != null) {
                    Image(
                        bitmap = qr,
                        contentDescription = "QR-код квитка",
                        modifier = Modifier.fillMaxSize().padding(12.dp)
                    )
                } else {
                    Text("QR недоступний", color = Color.Gray)
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(ticket.tariffName, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            StatusBadge(ticket.status)
        }
    }

    Spacer(Modifier.height(12.dp))

    Card(shape = ShapeLarge, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            InfoRow("Маршрут", ticket.routeLabel ?: "Будь-який")
            InfoRow("Ціна", "%.2f ₴".format(ticket.price))
            InfoRow("Придбано", ticket.purchasedAt)
            InfoRow("Діє до", ticket.validUntil)
        }
    }

    Spacer(Modifier.height(24.dp))
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}