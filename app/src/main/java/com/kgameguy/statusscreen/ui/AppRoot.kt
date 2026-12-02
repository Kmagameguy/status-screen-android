package com.kgameguy.statusscreen.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kgameguy.statusscreen.ui.login.LoginScreen
import com.kgameguy.statusscreen.ui.login.SessionViewModel
import com.kgameguy.statusscreen.ui.navigation.AppNavigation
import com.kgameguy.statusscreen.ui.sync.SyncViewModel

@Composable
fun AppRoot(factory: ViewModelProvider.Factory) {
    val sessionVm: SessionViewModel = viewModel(factory = factory)
    val syncVm: SyncViewModel = viewModel(factory = factory)
    val loggedIn by sessionVm.loggedIn.collectAsStateWithLifecycle()

    if (loggedIn) {
        AppNavigation(factory, sessionVm, syncVm)
    } else {
        val syncState by syncVm.state.collectAsStateWithLifecycle()
        LoginScreen(sessionVm, syncNotice = syncState.notice)
    }
}
