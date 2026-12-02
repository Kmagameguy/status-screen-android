package com.kgameguy.statusscreen.data.local

import androidx.room3.migration.Migration
// uncomment these when adding the first migration:
// import androidx.sqlite.SQLiteConnection
// import androidx.sqlite.execSQL

// To add a migration:
// 1. Change the entities and bump `version` in AppDatabase.
// 2. Add a migration object here and list it in ALL.
// 3. Build once (Build -> Assemble Project) so the new schema JSON is exported, and commit it.
// 4. Add a test to MigrationTest that upgrades from the previous version, then run it
//    (connectedDebugAndroidTest).
// 5. Never edit a migration that has shipped. Add a new one instead.

object Migrations {
    /**
     * example migration:
     * val MIGRATION_1_2: Migration = object : Migration(1, 2) {
     *     override suspend fun migrate(connection: SQLiteConnection) {
     *         connection.execSQL(
     *             "CREATE TABLE IF NOT EXISTS `something` (" +
     *                     "`uuid` TEXT NOT NULL, `note` TEXT NOT NULL, `date` TEXT NOT NULL, " +
     *                     "`updatedAt` INTEGER NOT NULL, PRIMARY KEY(`uuid`))"
     *         )
     *     }
     * }
     */
    val ALL: Array<Migration> = emptyArray()
}
