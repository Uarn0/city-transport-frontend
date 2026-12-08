package com.example.citytransport.koin

import androidx.room3.Room
import com.example.citytransport.data.AppDatabase
import com.example.citytransport.data.repos.CardRepository
import com.example.citytransport.data.repos.ProfileRepository
import com.example.citytransport.data.repos.TicketRepository
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            context = get(),
            klass = AppDatabase::class.java,
            name = "city_transport3.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single { get<AppDatabase>().cardDao() }
    single { get<AppDatabase>().ticketDao() }
    single { get<AppDatabase>().profileDao() }
    single { get<AppDatabase>().shiftDao() }

    single { ProfileRepository(get()) }
    single { CardRepository(get()) }
    single { TicketRepository(get(), get(), get()) }

}