package com.example.citytransport.koin

import com.example.citytransport.data.repos.AuthRepository
import com.example.citytransport.data.repos.TariffRepository
import com.example.citytransport.ktor.AuthApi
import com.example.citytransport.ktor.TariffApi
import com.example.citytransport.ktor.TokenStorage
import com.example.citytransport.ktor.createHttpClient
import org.koin.dsl.module

val networkModule = module {
    single { TokenStorage() }
    single { createHttpClient(get()) }
    single { TariffApi(get()) }
    single { TariffRepository(get()) }
    single { AuthApi(get()) }
    single { AuthRepository(get(), get()) }
}