package com.kgameguy.statusscreen.ui.common

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val mediumDate: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

fun LocalDate.mediumText(): String {
    return format(mediumDate)
}

fun formatIsoDate(iso: String): String {
    return LocalDate.parse(iso).mediumText()
}
