package com.kgameguy.statusscreen.data.sync

import com.kgameguy.statusscreen.data.local.outbox.PendingChange
import com.kgameguy.statusscreen.data.remote.Rejection

object RejectionPolicy {
    private val CONVERGING = setOf("superseded", "deleted")

    fun toFlag(sent: List<PendingChange>, rejected: List<Rejection>): Map<Long, String> {
        val byKey = rejected.associateBy { rejection -> rejection.type to rejection.uuid }
        val flagged = mutableMapOf<Long, String>()

        for (change in sent) {
            val rejection = byKey[change.type to change.uuid] ?: continue
            if (rejection.code in CONVERGING) {
                continue
            }
            flagged[change.id] = rejection.error.ifBlank { rejection.code }
        }
        return flagged
    }
}
