package com.kgameguy.statusscreen.data.settings

import kotlinx.coroutines.flow.StateFlow

interface SessionInfo {
    val loggedIn: StateFlow<Boolean>
    val serverUrl: String
    val accountEmail: String?
}

interface SessionStore : SessionInfo {
    val token: String?

    fun saveLogin(url: String, newToken: String, email: String)

    fun clearToken()

    fun clear()
}
