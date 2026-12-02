package com.kgameguy.statusscreen.data.repository

import com.kgameguy.statusscreen.data.local.AppDatabase
import com.kgameguy.statusscreen.data.remote.LoginException
import com.kgameguy.statusscreen.data.remote.LoginProblem
import com.kgameguy.statusscreen.data.remote.ServerAddress
import com.kgameguy.statusscreen.data.remote.SyncRemote
import com.kgameguy.statusscreen.data.settings.ProfileStore
import com.kgameguy.statusscreen.data.settings.SessionStore
import com.kgameguy.statusscreen.data.settings.SyncStateStore
import com.kgameguy.statusscreen.data.sync.SyncEngine
import com.kgameguy.statusscreen.data.sync.SyncScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

sealed interface SignInResult {
    object Success : SignInResult

    sealed interface Failure : SignInResult

    object InvalidServer : Failure
    object MissingCredentials : Failure
    object BadCredentials : Failure
    object TooManyAttempts : Failure
    data class UnexpectedStatus(val status: Int) : Failure
    data class Unreachable(val address: String, val detail: String) : Failure
    data class Other(val detail: String) : Failure
}

interface SessionRepository {
    suspend fun signIn(serverInput: String, email: String, password: String): SignInResult

    suspend fun signOut()
}

class RoomSessionRepository(
    private val database: AppDatabase,
    private val engine: SyncEngine,
    private val remote: SyncRemote,
    private val session: SessionStore,
    private val syncState: SyncStateStore,
    private val profile: ProfileStore,
    private val scheduler: SyncScheduler,
    private val deviceName: String,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SessionRepository {

    override suspend fun signIn(serverInput: String, email: String, password: String): SignInResult {
        val baseUrl = ServerAddress.normalize(serverInput) ?: return SignInResult.InvalidServer
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return SignInResult.MissingCredentials
        }

        try {
            val token = withContext(ioDispatcher) {
                remote.login(baseUrl, cleanEmail, password, deviceName)
            }

            val previous = session.accountEmail
            if (previous != null && !previous.equals(cleanEmail, ignoreCase = true)) {
                wipeLocalData()
            }

            engine.prepareFullResync()
            session.saveLogin(baseUrl, token, cleanEmail)
            scheduler.schedulePeriodic()
            return SignInResult.Success
        } catch (error: CancellationException) {
            throw error
        } catch (error: LoginException) {
            return when (error.problem) {
                LoginProblem.BAD_CREDENTIALS -> SignInResult.BadCredentials
                LoginProblem.TOO_MANY_ATTEMPTS -> SignInResult.TooManyAttempts
                LoginProblem.UNEXPECTED_STATUS -> SignInResult.UnexpectedStatus(error.status)
            }
        } catch (error: IOException) {
            return SignInResult.Unreachable(baseUrl, error.message ?: "")
        } catch (error: Exception) {
            return SignInResult.Other(error.message ?: error.javaClass.simpleName)
        }
    }

    override suspend fun signOut() {
        val token = session.token
        val url = session.serverUrl
        scheduler.cancelAll()

        if (token != null) {
            try {
                withContext(ioDispatcher) { remote.logout(url, token) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                // no-op
            }
        }

        wipeLocalData()
    }

    private suspend fun wipeLocalData() {
        engine.runExclusive {
            database.clearAllTables()
            session.clear()
            syncState.clear()
            profile.reset()
        }
    }
}
