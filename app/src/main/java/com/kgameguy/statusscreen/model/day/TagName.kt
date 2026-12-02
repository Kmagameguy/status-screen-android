package com.kgameguy.statusscreen.model.day

import com.kgameguy.statusscreen.model.format.Limits
import com.kgameguy.statusscreen.model.format.squish

object TagName {

    sealed interface Check {
        data class Valid(val name: String) : Check
        object Blank : Check
        data class TooLong(val max: Int) : Check
    }

    fun check(raw: String): Check {
        val name = squish(raw)

        if (name.isEmpty()) {
            return Check.Blank
        }
        if (name.length > Limits.MAX_TAG_NAME_LENGTH) {
            return Check.TooLong(Limits.MAX_TAG_NAME_LENGTH)
        }
        return Check.Valid(name)
    }
}
