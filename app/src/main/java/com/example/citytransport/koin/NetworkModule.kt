package com.example.citytransport.koin

import com.example.citytransport.data.repos.AuthRepository
import com.example.citytransport.data.repos.BalanceRepository
import com.example.citytransport.data.repos.PurchaseRepository
import com.example.citytransport.data.repos.RouteRepository
import com.example.citytransport.data.repos.ScanRepository
import com.example.citytransport.data.repos.TariffRepository
import com.example.citytransport.ktor.AuthApi
import com.example.citytransport.ktor.BalanceApi
import com.example.citytransport.ktor.PurchaseApi
import com.example.citytransport.ktor.RouteApi
import com.example.citytransport.ktor.ScanApi
import com.example.citytransport.ktor.TariffApi
import com.example.citytransport.ktor.TicketApi
import com.example.citytransport.ktor.TokenStorage
import com.example.citytransport.ktor.createHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val networkModule = module {
    single { TokenStorage(androidContext()) }
    single { createHttpClient(get()) }
    single { TariffApi(get()) }
    single { TariffRepository(get()) }
    single { AuthApi(get()) }
    single { AuthRepository(get(), get()) }
    single { TicketApi(get()) }

    single { RouteApi(get()) }
    single { RouteRepository(get()) }
    single { PurchaseApi(get()) }
    single { PurchaseRepository(get()) }

    single { BalanceApi(get()) }
    single { BalanceRepository(get()) }

    single { ScanApi(get()) }
    single { ScanRepository(get(),get(),get()) }
}