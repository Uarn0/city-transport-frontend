package com.example.citytransport.data.repos

import com.example.citytransport.data.dao.CardDao
import com.example.citytransport.data.entities.CardEntity
import kotlinx.coroutines.flow.Flow

class CardRepository(
    private val dao: CardDao
){
    fun getAll(): Flow<List<CardEntity>> = dao.getAll()

    suspend fun insert(card: CardEntity) = dao.insert(card)

//    suspend fun update(card: CardEntity) = dao.update(card)

    suspend fun deleteCard(card: CardEntity) = dao.delete(card)
}