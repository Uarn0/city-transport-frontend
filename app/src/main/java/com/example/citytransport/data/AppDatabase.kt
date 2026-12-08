package com.example.citytransport.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.citytransport.data.dao.CardDao
import com.example.citytransport.data.dao.ProfileDao
import com.example.citytransport.data.dao.ShiftDao
import com.example.citytransport.data.dao.TicketDao
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.data.entities.ProfileEntity
import com.example.citytransport.data.entities.ShiftEntity
import com.example.citytransport.data.entities.TicketEntity

@Database(
    entities = [
        CardEntity::class,
        TicketEntity::class,
        ProfileEntity::class,
        ShiftEntity::class
    ],
    version = 5,
)
abstract class AppDatabase : RoomDatabase(){
    abstract fun cardDao(): CardDao
    abstract fun profileDao(): ProfileDao
    abstract fun ticketDao(): TicketDao
    abstract fun shiftDao(): ShiftDao
}