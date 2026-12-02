package com.kgameguy.statusscreen.data.local

import android.content.Context
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val databaseName = "migration-test.db"
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        context.getDatabasePath(databaseName),
        BundledSQLiteDriver(),
        AppDatabase::class,
    )

    @Before
    fun removeStaleDatabase() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun removeDatabase() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun theExportedSchemaMatchesTheEntitiesAndOpensThroughRoom() {
        runBlocking {
            helper.createDatabase(1).close()

            val db = AppDatabase.create(context, databaseName)
            try {
                db.outboxDao().pendingOrdered(1, emptyList())
            } finally {
                db.close()
            }
        }
    }
}
