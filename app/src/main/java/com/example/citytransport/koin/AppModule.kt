package com.example.citytransport.koin

import com.example.citytransport.viewmodel.AuthViewModel
import com.example.citytransport.viewmodel.HomeViewModel
import com.example.citytransport.viewmodel.ProfileViewModel
import com.example.citytransport.viewmodel.TicketViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::TicketViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::AuthViewModel)
}