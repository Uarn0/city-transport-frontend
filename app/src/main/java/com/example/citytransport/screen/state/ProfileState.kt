package com.example.citytransport.screen.state

import com.example.citytransport.data.ProfileListItem

data class ProfileState(
    val profileId: Int = 1,
    val pfp: String? = null,
    val items: List<ProfileListItem> = emptyList(),
    val isLoading: Boolean = false
)