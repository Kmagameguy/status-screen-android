package com.kgameguy.statusscreen.data.local.outbox

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OutboxDao {
    @Query("SELECT COUNT(*) FROM pending_changes WHERE error IS NULL")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM pending_changes WHERE error IS NOT NULL")
    fun observeFlaggedCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(change: PendingChange)

    @Query(
        "SELECT * FROM pending_changes WHERE error IS NULL " +
                "ORDER BY CASE WHEN type IN (:laterTypes) THEN 1 ELSE 0 END, id LIMIT :limit"
    )
    suspend fun pendingOrdered(limit: Int, laterTypes: List<String>): List<PendingChange>

    @Query("DELETE FROM pending_changes WHERE id IN (:ids)")
    suspend fun clear(ids: List<Long>)

    @Query("DELETE FROM pending_changes WHERE type = :type AND uuid = :uuid")
    suspend fun clearFor(type: String, uuid: String)

    @Query("SELECT COUNT(*) FROM pending_changes WHERE type = :type AND uuid = :uuid")
    suspend fun countFor(type: String, uuid: String): Int

    @Query("UPDATE pending_changes SET error = :error WHERE id = :id")
    suspend fun flag(id: Long, error: String)

    @Query("UPDATE pending_changes SET error = NULL")
    suspend fun clearFlags()
}
