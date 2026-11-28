package com.example.citytransport.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.citytransport.data.dao.CardDao
import com.example.citytransport.data.entities.CardEntity
//@TypeConverters(Converters::class)
@Database(
    entities = [
        CardEntity::class
    ],
    version = 4,
)
abstract class AppDatabase : RoomDatabase(){
    abstract fun cardDao(): CardDao
}