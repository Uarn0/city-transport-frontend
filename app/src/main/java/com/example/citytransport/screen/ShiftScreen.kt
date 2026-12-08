package com.example.citytransport.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.data.dvo.ShiftDvo
import com.example.citytransport.screen.components.SelectableRow
import com.example.citytransport.ui.theme.AccentGreen
import com.example.citytransport.ui.theme.ShapeLarge
import com.example.citytransport.viewmodel.ShiftViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ShiftScreen(viewModel: ShiftViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.load() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Робоча зміна", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        state.error?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(12.dp))
        }

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxWidth().padding(40.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            state.shift != null -> ActiveShift(
                shift = state.shift!!,
                isBusy = state.isBusy,
                onEnd = viewModel::endShift
            )

            else -> StartShiftForm(
                state = state,
                onSelectRoute = viewModel::selectRoute,
                onVehicleChange = viewModel::setVehicle,
                onStart = viewModel::startShift
            )
        }
    }
}

@Composable
private fun ActiveShift(shift: ShiftDvo, isBusy: Boolean, onEnd: () -> Unit) {
    Card(
        shape = ShapeLarge,
        colors = CardDefaults.cardColors(containerColor = AccentGreen),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "Зміну відкрито",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(10.dp))
            Text(shift.routeLabel, color = Color.White)
            Text("Транспорт ${shift.vehicleNumber}", color = Color.White.copy(alpha = 0.9f))
            Text("Початок ${shift.startedAt}", color = Color.White.copy(alpha = 0.9f))
        }
    }

    Spacer(Modifier.height(16.dp))

    OutlinedButton(
        onClick = onEnd,
        enabled = !isBusy,
        shape = ShapeLarge,
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        Text(if (isBusy) "Завершуємо…" else "Завершити зміну")
    }
}

@Composable
private fun StartShiftForm(
    state: com.example.citytransport.screen.state.ShiftState,
    onSelectRoute: (String) -> Unit,
    onVehicleChange: (String) -> Unit,
    onStart: () -> Unit
) {
    Text("Маршрут", style = MaterialTheme.typography.titleSmall, color = Color.Gray)
    Spacer(Modifier.height(8.dp))

    state.routes.forEach { route ->
        SelectableRow(
            title = "№${route.number} · ${route.name}",
            subtitle = if (route.durationMinutes > 0)
                "${route.durationMinutes} хв у дорозі"
            else
                "Час у дорозі уточнюється",
            selected = state.selectedRouteId == route.id,
            onClick = { onSelectRoute(route.id) }
        )
        Spacer(Modifier.height(8.dp))
    }

    Spacer(Modifier.height(12.dp))

    OutlinedTextField(
        value = state.vehicleNumber,
        onValueChange = onVehicleChange,
        label = { Text("Номер транспорту") },
        placeholder = { Text("АА 1234 ВВ") },
        singleLine = true,
        shape = ShapeLarge,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(20.dp))

    Button(
        onClick = onStart,
        enabled = !state.isBusy && state.selectedRouteId != null,
        shape = ShapeLarge,
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        Text(if (state.isBusy) "Відкриваємо…" else "Відкрити зміну")
    }
}