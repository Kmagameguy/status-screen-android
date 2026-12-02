package com.kgameguy.statusscreen.ui.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kgameguy.statusscreen.data.repository.TagRepository
import com.kgameguy.statusscreen.data.repository.TagResult
import com.kgameguy.statusscreen.model.day.TagName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class TagsViewModel(private val tags: TagRepository) : ViewModel() {

    private val mutableMessage = MutableStateFlow<TagMessage?>(null)
    val message: StateFlow<TagMessage?> = mutableMessage.asStateFlow()

    fun toggleTag(tagUuid: String, date: LocalDate, on: Boolean) {
        viewModelScope.launch { tags.setOnDay(tagUuid, date, on) }
    }

    fun createTag(rawName: String) {
        val name = validName(rawName) ?: return
        viewModelScope.launch { finish(tags.create(name), name) }
    }

    fun renameTag(uuid: String, rawName: String) {
        val name = validName(rawName) ?: return
        viewModelScope.launch { finish(tags.rename(uuid, name), name) }
    }

    fun deleteTag(uuid: String) {
        mutableMessage.value = null
        viewModelScope.launch { tags.delete(uuid) }
    }

    private fun validName(raw: String): String? {
        return when (val check = TagName.check(raw)) {
            TagName.Check.Blank -> {
                mutableMessage.value = TagMessage.Blank
                null
            }
            is TagName.Check.TooLong -> {
                mutableMessage.value = TagMessage.TooLong(check.max)
                null
            }
            is TagName.Check.Valid -> {
                mutableMessage.value = null
                check.name
            }
        }
    }

    private fun finish(result: TagResult, name: String) {
        mutableMessage.value = when (result) {
            TagResult.DONE -> null
            TagResult.NAME_TAKEN -> TagMessage.Taken(name)
            TagResult.NOT_FOUND -> TagMessage.Missing
        }
    }
}
