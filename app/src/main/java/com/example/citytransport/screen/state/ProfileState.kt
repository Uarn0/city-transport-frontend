package com.example.citytransport.screen.state

import com.example.citytransport.data.ProfileListItem
import com.example.citytransport.data.dvo.UserDvo

data class ProfileState(
    val user: UserDvo? = null,
    val items: List<ProfileListItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedOut: Boolean = false
)