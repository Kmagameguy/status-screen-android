package com.kgameguy.statusscreen.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kgameguy.statusscreen.data.repository.SessionRepository
import com.kgameguy.statusscreen.data.repository.SignInResult
import com.kgameguy.statusscreen.data.settings.SessionInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionUiState(
    val signingIn: Boolean = false,
    val error: SignInResult.Failure? = null,
)

class SessionViewModel(
    private val sessions: SessionRepository,
    private val info: SessionInfo,
) : ViewModel() {

    val loggedIn: StateFlow<Boolean> = info.loggedIn

    private val mutableState = MutableStateFlow(SessionUiState())
    val state: StateFlow<SessionUiState> = mutableState.asStateFlow()

    fun savedServer(): String {
        return info.serverUrl
    }

    fun savedEmail(): String {
        return info.accountEmail ?: ""
    }

    fun signIn(serverInput: String, email: String, password: String) {
        mutableState.value = SessionUiState(signingIn = true)

        viewModelScope.launch {
            when (val result = sessions.signIn(serverInput, email, password)) {
                SignInResult.Success -> {
                    mutableState.update { current -> current.copy(signingIn = false) }
                }
                is SignInResult.Failure -> {
                    mutableState.update { current -> current.copy(signingIn = false, error = result) }
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch { sessions.signOut() }
    }
}
