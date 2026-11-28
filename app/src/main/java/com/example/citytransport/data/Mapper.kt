package com.example.citytransport.data

import com.example.citytransport.data.dvo.CardDvo
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.data.entities.TicketEntity

fun TicketEntity.toDvo(): TicketDvo{
    return TicketDvo(
        type = type,
        price = price,
        bonus = bonus
    )
}

//fun CardEntity.toDvo() : CardDvo{
//    return CardDvo()
//}