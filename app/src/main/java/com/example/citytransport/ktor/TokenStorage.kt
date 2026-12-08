package com.example.citytransport.ktor

import android.content.Context
import androidx.core.content.edit
import com.example.citytransport.data.dvo.UserDvo

class TokenStorage(context: Context) {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    @Volatile private var token: String? = null
    @Volatile private var user: UserDvo? = null

    fun current(): String? = token
    fun currentUser(): UserDvo? = user

    fun save(token: String, user: UserDvo, email: String, password: String) {
        this.token = token
        this.user = user
        prefs.edit {
            putString("email", email)
            putString("password", password)
            putBoolean("auto_login", true)
        }
    }

    fun savedEmail(): String = prefs.getString("email", "") ?: ""
    fun savedPassword(): String = prefs.getString("password", "") ?: ""
    fun autoLoginAllowed(): Boolean = prefs.getBoolean("auto_login", false)

    fun clearSession() {
        token = null
        user = null
        prefs.edit { putBoolean("auto_login", false) }
    }

    fun clearAll() {
        clearSession()
        prefs.edit { clear() }
    }
}