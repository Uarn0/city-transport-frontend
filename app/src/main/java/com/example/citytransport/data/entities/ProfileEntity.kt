package com.example.citytransport.data.entities

import android.net.Uri
import androidx.room3.Entity
import androidx.room3.PrimaryKey


@Entity("profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val pfp: String,
    val type: String,
)
