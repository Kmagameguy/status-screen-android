package com.kgameguy.statusscreen.ui.day

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kgameguy.statusscreen.R

sealed interface TagMessage {
    object Blank : TagMessage
    data class TooLong(val max: Int) : TagMessage
    data class Taken(val name: String) : TagMessage
    object Missing : TagMessage
}

@Composable
fun TagMessage.text(): String {
    return when (this) {
        TagMessage.Blank -> stringResource(R.string.tag_error_blank)
        is TagMessage.TooLong -> stringResource(R.string.tag_error_too_long, max)
        is TagMessage.Taken -> stringResource(R.string.tag_error_taken, name)
        TagMessage.Missing -> stringResource(R.string.tag_error_missing)
    }
}
