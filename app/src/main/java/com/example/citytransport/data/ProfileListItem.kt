package com.example.citytransport.data

import com.example.citytransport.data.dvo.ScanDvo
import com.example.citytransport.data.dvo.ScanReason
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.data.entities.TicketEntity

sealed interface ProfileListItem {
    data class Card(val card: CardEntity) : ProfileListItem
    data class Ticket(val ticket: TicketDvo) : ProfileListItem
    data class Scan(val scan: ScanDvo) : ProfileListItem
    data class ShiftHeader(
        val id: String,
        val title: String,
        val subtitle: String,
        val total: Int,
        val byReason: Map<ScanReason, Int>
    ) : ProfileListItem
}