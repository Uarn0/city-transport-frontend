package com.example.citytransport.data.repos

import com.example.citytransport.data.dao.TicketDao
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.mapper.toDvo
import com.example.citytransport.data.mapper.toEntity
import com.example.citytransport.ktor.TicketApi
import com.example.citytransport.ktor.TokenStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TicketRepository(
    private val api: TicketApi,
    private val dao: TicketDao,
    private val tokenStorage: TokenStorage
) {
    private fun userId(): String = tokenStorage.currentUser()?.id ?: ""

    fun observeTickets(): Flow<List<TicketDvo>> =
        dao.observeForUser(userId()).map { list -> list.map { it.toDvo() } }

    suspend fun refresh(): Boolean = runCatching {
        val uid = userId()
        dao.replaceForUser(uid, api.getMy().map { it.toEntity(uid) })
    }.isSuccess

    suspend fun getTicket(id: String): TicketDvo? =
        dao.findById(id)?.toDvo()
            ?: runCatching { api.getById(id).toEntity(userId()).toDvo() }.getOrNull()
}