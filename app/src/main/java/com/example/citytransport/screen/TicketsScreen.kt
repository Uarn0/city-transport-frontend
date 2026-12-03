package com.example.citytransport.screen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.screen.state.TicketState
import com.example.citytransport.screen.state.intent.TicketIntent
import com.example.citytransport.ui.theme.AccentGreen
import com.example.citytransport.ui.theme.BadgeGreenFg
import com.example.citytransport.viewmodel.TicketViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TicketScreen(viewModel: TicketViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selected = state.options.find { it.id == state.selectedOption }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        CardBonusInfo(bonusBalance = state.bonusBalance)

        Spacer(Modifier.height(16.dp))
        Text("Оберіть квиток", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        RadioButtonSingleSelection(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.weight(1f)
        )

        Button(
            onClick = { viewModel.onIntent(TicketIntent.Purchase) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(AccentGreen, BadgeGreenFg),
                            start = Offset(0f, Float.POSITIVE_INFINITY),
                            end = Offset(Float.POSITIVE_INFINITY, 0f)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (selected?.isBonusTrip == true) "Замовити поїздку"
                    else "Оплатити ${selected?.title ?: ""}",
                    color = Color.White
                )
            }

        }
    }
}

@Composable
fun CardBonusInfo(bonusBalance: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1C3229),
                            Color(0xFF2E4D3F)
                        ),
                        start = Offset(0f, Float.POSITIVE_INFINITY),
                        end = Offset(Float.POSITIVE_INFINITY, 0f)
                    )
                )
                .padding(16.dp)
        ) {

            Column(modifier = Modifier.padding(16.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Бонусна програма", color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "$bonusBalance бонусів · 1 бонус = 1 ₴",
                            color = Color.White.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome, null,
                            tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "$bonusBalance Б", color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFBE8C4))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AutoAwesome, null,
                        tint = Color(0xFFE08A00), modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "$bonusBalance бонусів на наступні поїздки",
                            color = Color(0xFF8A5A00),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "Кешбек 5% · 1 бонус = 1 ₴",
                            color = Color(0xFFB07A2E),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BonusBadge(text: String) {
    Text(
        text = text,
        color = Color(0xFF0C8F5A),
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFD6F5E3))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
fun RadioButtonSingleSelection(
    state: TicketState,
    onIntent: (TicketIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.options.forEach { option ->
            val selected = option.id == state.selectedOption
            val locked = option.isBonusTrip && !state.bonusUnlocked

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selected,
                        enabled = !locked,
                        onClick = { onIntent(TicketIntent.SelectOption(option.id)) },
                        role = Role.RadioButton
                    ),
                shape = RoundedCornerShape(10.dp),
                border = if (selected) BorderStroke(2.dp, Color(0xFF00B37E)) else null,
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) Color(0xFFF3F7F5) else Color.White
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(option.title, style = MaterialTheme.typography.bodyLarge)
                            if (option.bonus > 0) {
                                Spacer(Modifier.width(8.dp))
                                BonusBadge("+%.2f Б".format(option.bonus))
                            }
                        }
                        Text(
                            text = when {
                                !option.isBonusTrip -> option.subtitle
                                locked -> "Ще ${state.tripsUntilBonus} поїздок до розблокування"
                                else -> "Готово — безкоштовна поїздка"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }

                    if (locked) {
                        Icon(
                            Icons.Default.Lock, contentDescription = "Заблоковано",
                            tint = Color.Gray
                        )
                    } else {
                        RadioButton(selected = selected, onClick = null)
                    }
                }
            }
        }
    }
}
