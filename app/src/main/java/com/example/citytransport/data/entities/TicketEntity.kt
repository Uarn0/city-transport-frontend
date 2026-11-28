package com.example.citytransport.data.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey


@Entity(tableName = "tickets")
data class TicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: Int,
    val price: Double,
    val bonus: Double,
)