package com.kgameguy.statusscreen.model.format

import kotlin.math.abs

fun formatTenths(tenths: Int): String {
    val sign = if (tenths < 0) "-" else ""
    val magnitude = abs(tenths)
    return "$sign${magnitude / 10}.${magnitude % 10}"
}

fun formatSignedTenths(tenths: Int): String {
    val text = formatTenths(tenths)
    if (tenths > 0) {
        return "+$text"
    }
    return text
}

fun formatCount(number: Int): String {
    return "%,d".format(number)
}
