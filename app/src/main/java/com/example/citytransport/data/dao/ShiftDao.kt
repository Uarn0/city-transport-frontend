package com.example.citytransport.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.citytransport.data.entities.ShiftEntity

@Dao
interface ShiftDao {
    @Upsert
    suspend fun upsert(shift: ShiftEntity)

    @Query("SELECT * FROM shift WHERE userId = :userId")
    suspend fun allForUser(userId: String): List<ShiftEntity>
}