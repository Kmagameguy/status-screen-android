package com.kgameguy.statusscreen.testing

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.kgameguy.statusscreen.data.local.AppDatabase

fun inMemoryTestDatabase(context: Context): AppDatabase {
    return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .setDriver(BundledSQLiteDriver())
        .build()
}
