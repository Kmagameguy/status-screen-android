package com.kgameguy.statusscreen.ui.login

import com.kgameguy.statusscreen.data.repository.SignInResult
import com.kgameguy.statusscreen.testing.FakeSessionInfo
import com.kgameguy.statusscreen.testing.FakeSessionRepository
import com.kgameguy.statusscreen.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SessionViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val sessions = FakeSessionRepository()
    private val info = FakeSessionInfo()

    private fun viewModel(): SessionViewModel {
        return SessionViewModel(sessions, info)
    }

    @Test
    fun `a successful sign-in finishes without an error`() {
        val vm = viewModel()

        vm.signIn("172.16.0.1:11232", "me@example.com", "secret")

        assertEquals(listOf("signIn 172.16.0.1:11232 me@example.com"), sessions.calls)
        assertFalse(vm.state.value.signingIn)
        assertNull(vm.state.value.error)
    }

    @Test
    fun `a failed sign-in shows why`() {
        sessions.signInResult = SignInResult.BadCredentials
        val vm = viewModel()

        vm.signIn("server", "me@example.com", "wrong")

        assertEquals(SignInResult.BadCredentials, vm.state.value.error)
        assertFalse(vm.state.value.signingIn)
    }

    @Test
    fun `trying again clears the previous sign-in error`() {
        sessions.signInResult = SignInResult.BadCredentials
        val vm = viewModel()
        vm.signIn("server", "me@example.com", "wrong")

        sessions.signInResult = SignInResult.Success
        vm.signIn("server", "me@example.com", "right")

        assertNull(vm.state.value.error)
    }

    @Test
    fun `the sign-in form is prefilled from the saved account`() {
        info.serverUrl = "http://172.16.0.1:11232"
        info.accountEmail = "me@example.com"
        val vm = viewModel()

        assertEquals("http://172.16.0.1:11232", vm.savedServer())
        assertEquals("me@example.com", vm.savedEmail())
    }

    @Test
    fun `signing out is passed to the repository`() {
        val vm = viewModel()

        vm.signOut()

        assertEquals(listOf("signOut"), sessions.calls)
    }

    @Test
    fun `the signed-in flag mirrors the session`() {
        val vm = viewModel()

        info.loggedIn.value = false

        assertFalse(vm.loggedIn.value)
    }
}
