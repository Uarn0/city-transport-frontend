package com.example.citytransport.data.repos

import com.example.citytransport.data.dao.ProfileDao
import com.example.citytransport.data.entities.ProfileEntity

class ProfileRepository(
    private val dao: ProfileDao
) {
    suspend fun ensureProfile(id: Int) {
        dao.insert(ProfileEntity(id = id, pfp = "", type = "user"))
    }
}