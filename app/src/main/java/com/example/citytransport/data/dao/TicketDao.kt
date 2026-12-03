package com.example.citytransport.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.example.citytransport.data.ProfileWithTickets
import com.example.citytransport.data.entities.TicketEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface TicketDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ticket: TicketEntity)

    @Delete
    suspend fun delete(ticket: TicketEntity)



    @Transaction
    @Query("SELECT * FROM profile WHERE id = :profileId")
    fun getProfileWithTickets(profileId: Int): Flow<ProfileWithTickets?>

}