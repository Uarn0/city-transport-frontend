package com.example.citytransport.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.data.ProfileListItem
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.data.entities.TicketEntity
import com.example.citytransport.viewmodel.ProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "arrow"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Профіль", style = MaterialTheme.typography.titleLarge)
        }

        item {
            Button(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Мої квитки (${state.items.size})")
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.rotate(arrowRotation)
                )
            }
        }

        if (expanded) {
            if (state.items.isEmpty()) {
                item {
                    Text("Квитків поки немає", color = Color.Gray)
                }
            } else {
                items(
                    items = state.items,
                    key = { item ->
                        when (item) {
                            is ProfileListItem.Card -> "card_${item.card.id}"
                            is ProfileListItem.Ticket -> "ticket_${item.ticket.id}"
                        }
                    }
                ) { item ->
                    when (item) {
                        is ProfileListItem.Card -> CardListRow(item.card)
                        is ProfileListItem.Ticket -> TicketRow(item.ticket)
                    }
                }
            }
        }
    }
}

@Composable
fun TicketRow(ticket: TicketEntity, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Квиток", style = MaterialTheme.typography.bodyLarge)
                Text("%.2f ₴".format(ticket.price),
                    style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Text("+%.2f Б".format(ticket.bonus), color = Color.Gray)
        }
    }
}
@Composable
fun CardListRow(card: CardEntity, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp, 28.dp)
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
                Text("**** ${card.number} · ${card.month}/${card.year}",
                    style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}
