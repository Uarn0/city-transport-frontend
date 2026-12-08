package com.example.citytransport.screen.state.intent

sealed interface PurchaseIntent {
    data object Load : PurchaseIntent
    data class Init(val tariffId: String) : PurchaseIntent
    data class SelectTariff(val id: String) : PurchaseIntent
    data class SelectRoute(val id: String?) : PurchaseIntent
    data class SelectCard(val id: Int) : PurchaseIntent
    data object Buy : PurchaseIntent
}