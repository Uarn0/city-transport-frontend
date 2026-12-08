package com.example.citytransport.screen.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.ui.theme.ShapeLarge
import com.example.citytransport.ui.theme.ShapeSmall
import com.example.citytransport.ui.theme.generateQrBitmap

@Composable
fun TicketPreviewCard(
    ticket: TicketDvo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val qr = remember(ticket.qrPayload) { generateQrBitmap(ticket.qrPayload, 240) }

    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = ShapeLarge
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(ShapeSmall)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (qr != null) {
                    Image(
                        bitmap = qr,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().padding(5.dp)
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(ticket.tariffName, style = MaterialTheme.typography.titleSmall)
                Text(
                    ticket.routeLabel ?: "Будь-який маршрут",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Діє до ${ticket.validUntil}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}