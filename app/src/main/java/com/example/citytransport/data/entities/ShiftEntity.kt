package com.example.citytransport.data.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "shift")
data class ShiftEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val routeLabel: String,
    val vehicleNumber: String,
    val startedAt: String,
    val endedAt: String?,
    val isActive: Boolean
)