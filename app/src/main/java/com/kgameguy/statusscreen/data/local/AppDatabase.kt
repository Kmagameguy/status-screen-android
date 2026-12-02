package com.kgameguy.statusscreen.data.local

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.kgameguy.statusscreen.data.local.dao.BloodPressureDao
import com.kgameguy.statusscreen.data.local.dao.FoodDao
import com.kgameguy.statusscreen.data.local.dao.JournalDao
import com.kgameguy.statusscreen.data.local.dao.ReportDao
import com.kgameguy.statusscreen.data.local.dao.TagDao
import com.kgameguy.statusscreen.data.local.dao.WeightDao
import com.kgameguy.statusscreen.data.local.outbox.OutboxDao
import com.kgameguy.statusscreen.data.local.outbox.PendingChange
import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.entity.WeightEntry
import kotlinx.coroutines.Dispatchers

@Database(
    entities = [
        FoodEntry::class,
        WeightEntry::class,
        BloodPressureReading::class,
        JournalEntry::class,
        Tag::class,
        DayTag::class,
        PendingChange::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    abstract fun weightDao(): WeightDao
    abstract fun bloodPressureDao(): BloodPressureDao
    abstract fun journalDao(): JournalDao
    abstract fun tagDao(): TagDao
    abstract fun outboxDao(): OutboxDao
    abstract fun reportDao(): ReportDao

    companion object {
        const val DATABASE_NAME = "status_screen.db"

        fun create(context: Context, name: String = DATABASE_NAME): AppDatabase {
            return Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, name)
                .addMigrations(*Migrations.ALL)
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
        }
    }
}
