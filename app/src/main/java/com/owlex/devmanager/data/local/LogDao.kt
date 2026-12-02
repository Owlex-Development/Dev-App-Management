package com.owlex.devmanager.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDao {
    @Insert
    suspend fun insert(log: AppLogEntity)

    @Query("SELECT * FROM app_logs ORDER BY id DESC LIMIT 1000")
    fun observeAll(): Flow<List<AppLogEntity>>

    @Query("DELETE FROM app_logs WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM app_logs")
    suspend fun clear()

    /** Keeps only the newest [keep] lines so the log never grows without limit. */
    @Query("DELETE FROM app_logs WHERE id NOT IN (SELECT id FROM app_logs ORDER BY id DESC LIMIT :keep)")
    suspend fun trim(keep: Int)
}
