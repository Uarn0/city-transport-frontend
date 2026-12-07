package com.example.citytransport

import android.app.Application
import com.example.citytransport.koin.appModule
import com.example.citytransport.koin.databaseModule
import com.example.citytransport.koin.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            modules(appModule, databaseModule, networkModule)
        }
    }
}