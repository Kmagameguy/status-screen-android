package com.kgameguy.statusscreen.data.remote.codec

import com.kgameguy.statusscreen.model.entity.SyncRecord

class CodecRegistry(val all: List<RecordCodec<*>>) {
    private val byType: Map<String, RecordCodec<*>> = all.associateBy { codec -> codec.type }

    val dependentTypes: List<String> = all
        .filter { codec -> codec.parentType != null }
        .map { codec -> codec.type }

    fun forType(type: String): RecordCodec<*>? {
        return byType[type]
    }

    fun forRecord(record: SyncRecord): RecordCodec<*> {
        return all.first { codec -> codec.accepts(record) }
    }

    companion object {
        fun standard(): CodecRegistry {
            return CodecRegistry(
                listOf(
                    TagCodec,
                    FoodCodec,
                    WeightCodec,
                    BloodPressureCodec,
                    JournalCodec,
                    DayTagCodec,
                )
            )
        }
    }
}
