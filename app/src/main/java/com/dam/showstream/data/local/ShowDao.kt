package com.dam.showstream.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShowDao {
    @Query("SELECT * FROM shows ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<ShowEntity>>

    @Query("SELECT * FROM shows WHERE id = :id LIMIT 1")
    fun observeById(id: Int): Flow<ShowEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rows: List<ShowEntity>)

    @Query("DELETE FROM shows")
    suspend fun deleteAll()
}
