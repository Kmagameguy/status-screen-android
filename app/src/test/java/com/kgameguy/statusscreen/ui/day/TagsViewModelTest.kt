package com.kgameguy.statusscreen.ui.day

import com.kgameguy.statusscreen.data.repository.TagResult
import com.kgameguy.statusscreen.model.format.Limits
import com.kgameguy.statusscreen.testing.FakeTagRepository
import com.kgameguy.statusscreen.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class TagsViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val tags = FakeTagRepository()

    private fun viewModel(): TagsViewModel {
        return TagsViewModel(tags)
    }

    @Test
    fun `toggling a tag writes it to the given day`() {
        val vm = viewModel()

        vm.toggleTag("t1", LocalDate.of(2026, 11, 4), true)

        assertEquals(listOf("setOnDay t1 2026-11-04 true"), tags.calls)
    }

    @Test
    fun `a blank tag name is refused without touching the repository`() {
        val vm = viewModel()

        vm.createTag("   ")

        assertEquals(TagMessage.Blank, vm.message.value)
        assertTrue(tags.calls.isEmpty())
    }

    @Test
    fun `a tag name over the limit is refused`() {
        val vm = viewModel()

        vm.createTag("x".repeat(Limits.MAX_TAG_NAME_LENGTH + 1))

        assertEquals(TagMessage.TooLong(Limits.MAX_TAG_NAME_LENGTH), vm.message.value)
        assertTrue(tags.calls.isEmpty())
    }

    @Test
    fun `a tag name is cleaned up before it is saved`() {
        val vm = viewModel()

        vm.createTag("  Bad    Headache ")

        assertEquals(listOf("create Bad Headache"), tags.calls)
        assertNull(vm.message.value)
    }

    @Test
    fun `a name that is already taken is explained`() {
        tags.createResult = TagResult.NAME_TAKEN
        val vm = viewModel()

        vm.createTag("Migraine")

        assertEquals(TagMessage.Taken("Migraine"), vm.message.value)
    }

    @Test
    fun `renaming a tag that vanished is explained, and a later success clears the message`() {
        val vm = viewModel()

        tags.renameResult = TagResult.NOT_FOUND
        vm.renameTag("t1", "Headache")
        assertEquals(TagMessage.Missing, vm.message.value)

        tags.renameResult = TagResult.DONE
        vm.renameTag("t1", "Headache")
        assertNull(vm.message.value)
    }

    @Test
    fun `deleting a tag clears any message`() {
        val vm = viewModel()
        vm.createTag("   ")

        vm.deleteTag("t1")

        assertNull(vm.message.value)
        assertEquals(listOf("delete t1"), tags.calls)
    }
}
