package com.example.citytransport.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.data.dvo.ScanResultDvo
import com.example.citytransport.screen.components.BarcodeScannerView
import com.example.citytransport.ui.theme.AccentGreen
import com.example.citytransport.ui.theme.ShapeLarge
import com.example.citytransport.viewmodel.ScannerViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ScannerScreen(viewModel: ScannerViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var useFrontCamera by remember { mutableStateOf(false) }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) { viewModel.loadShift() }

    LaunchedEffect(state.shift, hasPermission) {
        if (state.shift != null && !hasPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val hasShift = state.shift != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Перевірка квитків", style = MaterialTheme.typography.headlineSmall)
            IconButton(
                onClick = { useFrontCamera = !useFrontCamera },
                enabled = hasShift
            ) {
                Icon(Icons.Default.Cameraswitch, contentDescription = "Змінити камеру")
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = state.shift?.let { "Зміна: ${it.routeLabel} · ${it.vehicleNumber}" }
                ?: "Зміна не відкрита",
            style = MaterialTheme.typography.bodySmall,
            color = if (hasShift) Color.Gray else MaterialTheme.colorScheme.error
        )

        Spacer(Modifier.height(16.dp))

        if (hasShift) {
            Text(
                text = "Відскануйте QR-код квитка",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(ShapeLarge),
            contentAlignment = Alignment.Center
        ) {
            when {
                !hasShift -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text("Зміну не відкрито", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Перейдіть на вкладку «Зміна» і відкрийте робочу зміну, " +
                                "щоб сканувати квитки",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }

                !hasPermission -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Потрібен доступ до камери", textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Дозволити")
                    }
                }

                else -> BarcodeScannerView(
                    useFrontCamera = useFrontCamera,
                    paused = state.isChecking || state.result != null,
                    onScanned = { payload -> viewModel.verify(payload) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            state.isChecking -> LinearProgressIndicator(Modifier.fillMaxWidth())

            state.result != null -> {
                ScanResultCard(state.result!!)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.clear() },
                    shape = ShapeLarge,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) { Text("Сканувати наступний") }
            }

            state.error != null -> Text(
                text = state.error!!,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun ScanResultCard(result: ScanResultDvo) {
    val accent = if (result.isValid) AccentGreen else Color(0xFFC0392B)

    Card(
        shape = ShapeLarge,
        colors = CardDefaults.cardColors(containerColor = accent),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (result.isValid) "ДІЙСНИЙ" else "НЕДІЙСНИЙ",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(result.message, color = Color.White, textAlign = TextAlign.Center)

            if (result.isValid) {
                Spacer(Modifier.height(12.dp))
                result.tariffName?.let { Text(it, color = Color.White.copy(alpha = 0.9f)) }
                result.routeNumber?.let { Text("Маршрут №$it", color = Color.White.copy(alpha = 0.9f)) }
                result.validUntil?.let { Text("Діє до $it", color = Color.White.copy(alpha = 0.9f)) }
            }
        }
    }
}