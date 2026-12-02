package com.kgameguy.statusscreen.model.format

import java.math.BigDecimal
import java.math.RoundingMode

fun parseTenths(input: String): Int? {
    val value = input.trim().replace(',', '.').toBigDecimalOrNull() ?: return null

    val tenths = value.movePointRight(1).setScale(0, RoundingMode.HALF_UP)
    if (tenths.signum() > 0 && tenths <= BigDecimal(9999)) {
        return tenths.toInt()
    }
    return null
}

fun squish(text: String): String {
    val builder = StringBuilder()
    var pendingSpace = false

    for (char in text) {
        if (char.isWhitespace()) {
            pendingSpace = builder.isNotEmpty()
        } else {
            if (pendingSpace) {
                builder.append(' ')
            }
            pendingSpace = false
            builder.append(char)
        }
    }
    return builder.toString()
}
