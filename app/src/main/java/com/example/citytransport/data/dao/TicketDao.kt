package com.example.citytransport.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.example.citytransport.data.ProfileWithTickets
import com.example.citytransport.data.entities.TicketEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface TicketDao {

    @Query("SELECT * FROM ticket WHERE userId = :userId ORDER BY purchasedAt DESC")
    fun observeForUser(userId: String): Flow<List<TicketEntity>>

    @Query("SELECT * FROM ticket WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): TicketEntity?

    @Upsert
    suspend fun upsertAll(tickets: List<TicketEntity>)

    @Query("DELETE FROM ticket WHERE userId = :userId")
    suspend fun clearForUser(userId: String)

    @Transaction
    suspend fun replaceForUser(userId: String, tickets: List<TicketEntity>) {
        clearForUser(userId)
        upsertAll(tickets)
    }
}