package com.example.citytransport.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.screen.state.TicketState
import com.example.citytransport.screen.state.intent.TicketIntent
import com.example.citytransport.viewmodel.TicketViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TicketScreen(viewModel: TicketViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(Modifier
        .fillMaxWidth()
        .padding(16.dp)) {
        CardBonusInfo()
        RadioButtonSingleSelection(state = state, onIntent = viewModel::onIntent)
    }
}

@Composable
fun CardBonusInfo() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RectangleShape
    ) {
        Text("Бонусна програма")
        Text("32 бонуси · 1 бонус = 1 ₴")
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("32 Б")
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null
            )
        }
    }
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
        state.options.forEach { text ->
            val selected = text == state.selectedOption
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selected,
                        onClick = { onIntent(TicketIntent.SelectOption(text)) },
                        role = Role.RadioButton
                    ),
                shape = RoundedCornerShape(16.dp),
                border = if (selected) BorderStroke(2.dp, Color(0xFF00B37E)) else null,
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Одноразовий · 1 година · автобус №24",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    RadioButton(
                        selected = selected,
                        onClick = null
                    )
                }
            }
        }
    }
}