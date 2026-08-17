package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.UnlockLog
import kotlinx.coroutines.flow.Flow

@Dao
interface UnlockLogDao {
    @Query("SELECT * FROM unlock_logs ORDER BY timestamp DESC LIMIT 50")
    fun getRecentLogs(): Flow<List<UnlockLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: UnlockLog)

    @Query("DELETE FROM unlock_logs")
    suspend fun clearLogs()
}
