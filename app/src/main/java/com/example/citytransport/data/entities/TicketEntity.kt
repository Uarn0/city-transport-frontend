package com.example.citytransport.data.entities

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey


@Entity(tableName = "ticket")
data class TicketEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val tariffName: String,
    val price: Double,
    val routeLabel: String?,
    val qrPayload: String,
    val status: Int,
    val purchasedAt: String,
    val validUntil: String
)