package com.kgameguy.statusscreen.ui.sync

import com.kgameguy.statusscreen.model.sync.SyncResult
import com.kgameguy.statusscreen.testing.FakeSessionInfo
import com.kgameguy.statusscreen.testing.FakeSyncRepository
import com.kgameguy.statusscreen.testing.FakeSyncStateInfo
import com.kgameguy.statusscreen.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SyncViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val sync = FakeSyncRepository()
    private val session = FakeSessionInfo()
    private val syncState = FakeSyncStateInfo()

    private fun viewModel(): SyncViewModel {
        return SyncViewModel(sync, session, syncState)
    }

    @Test
    fun `an unreachable server becomes an offline notice`() {
        sync.syncResult = SyncResult.Offline("no route")
        val vm = viewModel()

        vm.syncNow()

        assertEquals(SyncNotice.Offline("no route"), vm.state.value.notice)
        assertFalse(vm.state.value.syncing)
    }

    @Test
    fun `a revoked login becomes an auth notice, and a later good sync clears it`() {
        sync.syncResult = SyncResult.AuthFailed
        val vm = viewModel()
        vm.syncNow()
        assertEquals(SyncNotice.AuthFailed, vm.state.value.notice)

        sync.syncResult = SyncResult.Success(2)
        vm.syncNow()

        assertNull(vm.state.value.notice)
    }

    @Test
    fun `an unexpected failure keeps its technical detail`() {
        sync.syncResult = SyncResult.Failed("HTTP 500")
        val vm = viewModel()

        vm.syncNow()

        assertEquals(SyncNotice.Failed("HTTP 500"), vm.state.value.notice)
    }

    @Test
    fun `asking to sync while one is already running does nothing`() {
        val gate = CompletableDeferred<Unit>()
        sync.syncGate = gate
        val vm = viewModel()

        vm.syncNow()
        assertTrue(vm.state.value.syncing)
        vm.syncNow()

        assertEquals(listOf("syncNow"), sync.calls)

        gate.complete(Unit)
        assertFalse(vm.state.value.syncing)
    }

    @Test
    fun `retrying refused changes un-flags them and then syncs`() {
        val vm = viewModel()

        vm.retryFlagged()

        assertEquals(listOf("retryFlagged", "syncNow"), sync.calls)
    }

    @Test
    fun `the pending and refused counts come from the repository`() {
        val vm = viewModel()

        sync.pending.value = 3
        sync.flagged.value = 1

        assertEquals(3, vm.state.value.pendingCount)
        assertEquals(1, vm.state.value.flaggedCount)
    }

    @Test
    fun `the last sync time follows the sync state`() {
        val vm = viewModel()

        syncState.lastSyncAt.value = 42L

        assertEquals(42L, vm.state.value.lastSyncAt)
    }

    @Test
    fun `clearing the notice removes it`() {
        sync.syncResult = SyncResult.Offline("x")
        val vm = viewModel()
        vm.syncNow()

        vm.clearNotice()

        assertNull(vm.state.value.notice)
    }

    @Test
    fun `signing in triggers a sync`() {
        session.loggedIn.value = false
        val vm = viewModel()
        assertTrue(sync.calls.isEmpty())

        session.loggedIn.value = true

        assertEquals(listOf("syncNow"), sync.calls)
        assertNull(vm.state.value.notice)
    }

    @Test
    fun `already being signed in when created does not sync by itself`() {
        viewModel()

        assertTrue(sync.calls.isEmpty())
    }

    @Test
    fun `signing out does not sync`() {
        viewModel()

        session.loggedIn.value = false

        assertTrue(sync.calls.isEmpty())
    }
}
