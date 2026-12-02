package com.kgameguy.statusscreen.model.sync

object SyncType {
    const val FOOD           = "food_entry"
    const val WEIGHT         = "weight_entry"
    const val BLOOD_PRESSURE = "blood_pressure_reading"
    const val JOURNAL        = "journal_entry"
    const val TAG            = "tag"
    const val DAY_TAG        = "day_tag"
}

object SyncOp {
    const val UPSERT = "upsert"
    const val DELETE = "delete"
}
