package com.kgameguy.statusscreen.model.sync

import com.kgameguy.statusscreen.model.entity.SyncRecord

class RemoteChanges(
    val deletes: List<Pair<String, String>>    = emptyList(),
    val upserts: Map<String, List<SyncRecord>> = emptyMap(),
) {
    inline fun <reified T : SyncRecord> records(): List<T> {
        return upserts.values.flatten().filterIsInstance<T>()
    }
}
