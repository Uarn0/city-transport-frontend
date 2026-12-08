package com.example.citytransport.screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.citytransport.data.dvo.TicketStatus
import com.example.citytransport.ui.theme.AccentGreen

@Composable
fun StatusBadge(status: TicketStatus) {
    val [label, color] = when (status) {
        TicketStatus.ACTIVE  -> "Активний" to AccentGreen
        TicketStatus.USED    -> "Використаний" to Color.Gray
        TicketStatus.EXPIRED -> "Прострочений" to Color(0xFFC0392B)
        TicketStatus.UNKNOWN -> "—" to Color.Gray
    }
    Text(
        text = label,
        color = Color.White,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}