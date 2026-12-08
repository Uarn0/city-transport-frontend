package com.example.citytransport.data.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val number: Int,
    val cvv: Int,
    val month: Int,
    val year: Int,
    val colorStart: Long,
    val colorEnd: Long,
    val balance: Double = 0.0
)