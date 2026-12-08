package com.example.citytransport.data.repos

import com.example.citytransport.data.ProfileWithTickets
import com.example.citytransport.data.dao.TicketDao
import com.example.citytransport.data.dvo.TicketDvo
import com.example.citytransport.data.entities.TicketEntity
import com.example.citytransport.data.mapper.toDvo
import com.example.citytransport.ktor.TicketApi
import kotlinx.coroutines.flow.Flow

class TicketRepository(
    private val dao: TicketDao,
    private val api: TicketApi
) {
    suspend fun getMyTickets(): List<TicketDvo> =
        api.getMy().map { it.toDvo() }

    fun getProfileWithTickets(profileId: Int): Flow<ProfileWithTickets?> =
        dao.getProfileWithTickets(profileId)

    suspend fun insert(ticket: TicketEntity) = dao.insert(ticket)

    suspend fun getTicket(id: String): TicketDvo = api.getById(id).toDvo()
}