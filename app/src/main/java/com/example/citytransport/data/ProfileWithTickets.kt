package com.example.citytransport.data

import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.citytransport.data.entities.ProfileEntity
import com.example.citytransport.data.entities.TicketEntity

data class ProfileWithTickets(
    @Embedded val profile: ProfileEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["profileId"]
    )
    val tickets: List<TicketEntity>
)