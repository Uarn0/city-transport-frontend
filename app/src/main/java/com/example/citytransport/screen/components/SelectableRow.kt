package com.example.citytransport.screen.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.ui.theme.AccentGreen
import com.example.citytransport.ui.theme.ShapeBadge
import com.example.citytransport.ui.theme.ShapeMedium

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
fun CardSelectRow(card: CardEntity, selected: Boolean, onClick: () -> Unit) {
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
                Text(
                    "${card.month}/${card.year}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = AccentGreen)
            )
        }
    }
}