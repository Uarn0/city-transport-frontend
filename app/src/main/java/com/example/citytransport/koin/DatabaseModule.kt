package com.example.citytransport.koin

import androidx.room3.Room
import com.example.citytransport.data.AppDatabase
import com.example.citytransport.data.repos.CardRepository
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            context = get(),
            klass = AppDatabase::class.java,
            name = "compose_sample_database"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single { get<AppDatabase>().cardDao() }

    single { CardRepository(get()) }
}