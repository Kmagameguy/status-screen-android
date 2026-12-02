package com.kgameguy.statusscreen.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Query("SELECT * FROM tags ORDER BY name COLLATE NOCASE, uuid")
    fun observeTags(): Flow<List<Tag>>

    @Query("SELECT * FROM day_tags WHERE date = :date")
    fun observeDayTags(date: String): Flow<List<DayTag>>

    @Query("SELECT DISTINCT date FROM day_tags WHERE date BETWEEN :start AND :end")
    fun observeDayTagDatesBetween(start: String, end: String): Flow<List<String>>

    @Query("SELECT * FROM tags WHERE uuid = :uuid")
    suspend fun findTag(uuid: String): Tag?

    @Query("SELECT * FROM day_tags WHERE uuid = :uuid")
    suspend fun findDayTag(uuid: String): DayTag?

    @Query("SELECT * FROM day_tags WHERE tagUuid = :tagUuid AND date = :date")
    suspend fun dayTagsFor(tagUuid: String, date: String): List<DayTag>

    @Query("SELECT uuid FROM day_tags WHERE tagUuid = :tagUuid")
    suspend fun dayTagUuidsForTag(tagUuid: String): List<String>

    @Query("SELECT COUNT(*) FROM tags WHERE LOWER(name) = LOWER(:name) AND uuid != :exceptUuid")
    suspend fun countTagsNamed(name: String, exceptUuid: String): Int

    @Query("SELECT uuid FROM tags")
    suspend fun allTagUuids(): List<String>

    @Query("SELECT uuid FROM day_tags")
    suspend fun allDayTagUuids(): List<String>

    @Upsert
    suspend fun upsertTag(tag: Tag)

    @Upsert
    suspend fun upsertDayTag(dayTag: DayTag)

    @Query("DELETE FROM tags WHERE uuid = :uuid")
    suspend fun deleteTag(uuid: String)

    @Query("DELETE FROM day_tags WHERE uuid = :uuid")
    suspend fun deleteDayTag(uuid: String)

    @Query("DELETE FROM day_tags WHERE tagUuid = :tagUuid")
    suspend fun deleteDayTagsOfTag(tagUuid: String)
}
