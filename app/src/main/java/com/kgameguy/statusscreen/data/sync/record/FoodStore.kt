package com.kgameguy.statusscreen.data.sync.record

import com.kgameguy.statusscreen.data.local.dao.FoodDao
import com.kgameguy.statusscreen.model.entity.FoodEntry

class FoodStore(private val dao: FoodDao) : RecordStore<FoodEntry> {
    override val tableName: String = "food_entries"

    override suspend fun find(uuid: String): FoodEntry? {
        return dao.find(uuid)
    }

    override suspend fun allUuids(): List<String> {
        return dao.allUuids()
    }

    override suspend fun upsert(record: FoodEntry) {
        dao.upsert(record)
    }

    override suspend fun delete(uuid: String) {
        dao.delete(uuid)
    }
}
