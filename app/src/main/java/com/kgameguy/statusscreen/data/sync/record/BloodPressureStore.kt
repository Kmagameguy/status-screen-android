package com.kgameguy.statusscreen.data.sync.record

import com.kgameguy.statusscreen.data.local.dao.BloodPressureDao
import com.kgameguy.statusscreen.model.entity.BloodPressureReading

class BloodPressureStore(private val dao: BloodPressureDao) : RecordStore<BloodPressureReading> {
    override val tableName: String = "blood_pressure_readings"

    override suspend fun find(uuid: String): BloodPressureReading? {
        return dao.find(uuid)
    }

    override suspend fun allUuids(): List<String> {
        return dao.allUuids()
    }

    override suspend fun upsert(record: BloodPressureReading) {
        dao.upsert(record)
    }

    override suspend fun delete(uuid: String) {
        dao.delete(uuid)
    }

    override suspend fun findInSameSlot(record: BloodPressureReading): BloodPressureReading? {
        return dao.findForDate(record.date)
    }
}
