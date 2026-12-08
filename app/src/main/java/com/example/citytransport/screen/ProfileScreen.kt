package com.example.citytransport.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.data.ProfileListItem
import com.example.citytransport.data.domain.AppRole
import com.example.citytransport.data.domain.roleOf
import com.example.citytransport.data.dvo.ScanDvo
import com.example.citytransport.data.dvo.ScanReason
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.dvo.UserDvo
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.screen.components.StatusBadge
import com.example.citytransport.screen.state.intent.ProfileIntent
import com.example.citytransport.ui.theme.AccentGreen
import com.example.citytransport.ui.theme.ShapeLarge
import com.example.citytransport.ui.theme.cardProfileGradients
import com.example.citytransport.ui.theme.profilePictureGradients
import com.example.citytransport.viewmodel.ProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreen(
    onLoggedOut: () -> Unit,
    onOpenTicket: (String) -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.handleIntent(ProfileIntent.Refresh)
    }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.loggedOut) {
        if (state.loggedOut) onLoggedOut()
    }

    val cardsCount = state.items.count { it is ProfileListItem.Card }
    val ticketsCount = state.items.count { it is ProfileListItem.Ticket }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ProfileHeader(
                user = state.user,
                onLogoutClick = { showLogoutDialog = true }
            )
        }
        val role = roleOf(state.user?.role ?: "")

        item {

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (role == AppRole.PASSENGER) {
                    StatCard("Картки", cardsCount, Modifier.weight(1f))
                    StatCard("Квитки", ticketsCount, Modifier.weight(1f))
                } else {
                    StatCard("Сканувань", state.scansTotal, Modifier.weight(1f))
                    StatCard("Дійсних", state.scansSuccess, Modifier.weight(1f), accent = AccentGreen)
                    StatCard("Відхилено", state.scansFailed, Modifier.weight(1f), accent = Color(0xFFC0392B))
                }
            }
        }

        state.error?.let { message ->
            item {
                Text(
                    "Не вдалося завантажити: $message",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        item {
            Text(
                text = if (role == AppRole.PASSENGER) "Мої дані" else "Історія сканувань",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
        }

        if (state.items.isEmpty()) {
            item {
                Text(
                    "Поки порожньо",
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(
                items = state.items,
                key = { item ->
                    when (item) {
                        is ProfileListItem.Card -> "card_${item.card.id}"
                        is ProfileListItem.Ticket -> "ticket_${item.ticket.id}"
                        is ProfileListItem.Scan -> "scan_${item.scan.id}"
                        is ProfileListItem.ShiftHeader -> "shift_${item.id}"
                    }
                }
            ) { item ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    when (item) {
                        is ProfileListItem.Card -> CardListRow(item.card)
                        is ProfileListItem.Ticket -> TicketRow(
                            ticket = item.ticket,
                            onClick = { onOpenTicket(item.ticket.id) }
                        )
                        is ProfileListItem.Scan -> ScanHistoryRow(item.scan)
                        is ProfileListItem.ShiftHeader -> ShiftHeaderRow(item)
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Вийти з акаунта?") },
            text = { Text("Логін і пароль збережуться, щоб увійти швидше.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    viewModel.handleIntent(ProfileIntent.Logout)
                }) { Text("Вийти", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Скасувати") }
            }
        )
    }
}
private fun reasonLabel(reason: ScanReason): String = when (reason) {
    ScanReason.VALID -> "Дійсних"
    ScanReason.ALREADY_USED -> "Повторних"
    ScanReason.EXPIRED -> "Прострочених"
    ScanReason.INVALID_CODE -> "Недійсний код"
    ScanReason.OTHER -> "Інші"
}

private fun reasonColor(reason: ScanReason): Color = when (reason) {
    ScanReason.VALID -> AccentGreen
    ScanReason.ALREADY_USED -> Color(0xFFD68910)
    ScanReason.EXPIRED -> Color(0xFFC0392B)
    ScanReason.INVALID_CODE -> Color(0xFF8E44AD)
    ScanReason.OTHER -> Color.Gray
}


@Composable
fun ShiftHeaderRow(item: ProfileListItem.ShiftHeader, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp)) {
        Text(item.title, style = MaterialTheme.typography.titleSmall)

        if (item.subtitle.isNotBlank()) {
            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Усього ${item.total}",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )

        Spacer(Modifier.height(2.dp))

        ScanReason.entries
            .filter { (item.byReason[it] ?: 0) > 0 }
            .forEach { reason ->
                Text(
                    text = "${reasonLabel(reason)} — ${item.byReason[reason]}",
                    style = MaterialTheme.typography.labelMedium,
                    color = reasonColor(reason)
                )
            }
    }
}
@Composable
fun ScanHistoryRow(scan: ScanDvo, modifier: Modifier = Modifier) {
    val accent = if (scan.isSuccess) AccentGreen else Color(0xFFC0392B)

    Card(modifier = modifier.fillMaxWidth(), shape = ShapeLarge) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp, 40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(scan.message, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = scan.routeLabel ?: "Без маршруту",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            Text(
                text = scan.scannedAt,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun ProfileHeader(user: UserDvo?, onLogoutClick: () -> Unit) {

    val paletteIndex = remember { cardProfileGradients.indices.random() }
    val cardColors = cardProfileGradients[paletteIndex]
    val avatarColors = profilePictureGradients[paletteIndex]

    val headerBrush = remember(cardColors) {
        object : ShaderBrush() {
            override fun createShader(size: Size): Shader = RadialGradientShader(
                colors = listOf(
                    cardColors.first,
                    cardColors.first,
                    cardColors.second
                ),
                colorStops = listOf(0f, 0.40f, 1f),
                center = Offset(size.width / 2f, size.height * 0.30f),
                radius = size.width * 0.80f
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerBrush)
    ) {

        IconButton(
            onClick = onLogoutClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Вийти",
                tint = Color.White.copy(alpha = 0.85f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(avatarColors.first, avatarColors.second)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user?.fullName?.firstOrNull()?.uppercase() ?: "?",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = user?.fullName ?: "Гість",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = user?.email ?: "—",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall
            )

            if (user != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = roleLabel(user.role),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun roleLabel(role: String) = when (role.lowercase()) {
    "passenger", "user" -> "Пасажир"
    "controller", "driver", "inspector" -> "Контролер"
    "admin", "carrier" -> "Адміністратор"
    else -> role
}

@Composable
private fun StatCard(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    accent: Color? = null
) {
    Card(
        modifier = modifier,
        shape = ShapeLarge,
        colors = CardDefaults.cardColors(
            containerColor = accent?.copy(alpha = 0.12f)
                ?: MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$value",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = accent ?: MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = accent ?: Color.Gray,
                maxLines = 1
            )
        }
    }
}
@Composable
fun CardListRow(card: CardEntity, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp, 30.dp)
                    .clip(RoundedCornerShape(4.dp))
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
            Column {
                Text("Транспортна картка", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "**** ${card.number} · ${card.month}/${card.year}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun TicketRow(
    ticket: TicketDvo,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = ShapeLarge
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(ticket.tariffName, style = MaterialTheme.typography.bodyLarge)
                ticket.routeLabel?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                Text(
                    "Діє до ${ticket.validUntil}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("%.2f ₴".format(ticket.price))
                Spacer(Modifier.height(4.dp))
                StatusBadge(ticket.status)
            }
        }
    }
}
