package com.example.citytransport.data.repos

import com.example.citytransport.data.ProfileWithTickets
import com.example.citytransport.data.dao.TicketDao
import com.example.citytransport.data.entities.TicketEntity
import kotlinx.coroutines.flow.Flow

class TicketRepository(
    private val dao: TicketDao,
) {
    fun getProfileWithTickets(profileId: Int): Flow<ProfileWithTickets?> =
        dao.getProfileWithTickets(profileId)

    suspend fun insert(ticket: TicketEntity) = dao.insert(ticket)
}