package com.kgameguy.statusscreen.data.settings

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PrefsSessionStore(
    private val prefs: SharedPreferences,
    private val cipher: TokenCipher = TokenCipher(),
) : SessionStore {

    @Volatile
    private var currentToken: String? = prefs.getString(KEY_TOKEN, null)?.let(cipher::decrypt)

    @Volatile
    private var currentServerUrl: String = prefs.getString(KEY_SERVER_URL, null) ?: ""

    @Volatile
    private var currentEmail: String? = prefs.getString(KEY_EMAIL, null)

    private val loggedInState = MutableStateFlow(currentToken != null)

    override val loggedIn: StateFlow<Boolean> = loggedInState.asStateFlow()

    override val token: String?
        get() {
            return currentToken
        }

    override val serverUrl: String
        get() {
            return currentServerUrl
        }

    override val accountEmail: String?
        get() {
            return currentEmail
        }

    override fun saveLogin(url: String, newToken: String, email: String) {
        prefs.edit {
            putString(KEY_SERVER_URL, url)
            putString(KEY_TOKEN, cipher.encrypt(newToken))
            putString(KEY_EMAIL, email)
        }

        currentServerUrl    = url
        currentToken        = newToken
        currentEmail        = email
        loggedInState.value = true
    }

    override fun clearToken() {
        prefs.edit { remove(KEY_TOKEN) }
        currentToken        = null
        loggedInState.value = false
    }

    override fun clear() {
        prefs.edit {
            remove(KEY_TOKEN)
            remove(KEY_EMAIL)
        }
        currentToken        = null
        currentEmail        = null
        loggedInState.value = false
    }

    private companion object {
        const val KEY_TOKEN      = "token"
        const val KEY_SERVER_URL = "server_url"
        const val KEY_EMAIL      = "account_email"
    }
}
