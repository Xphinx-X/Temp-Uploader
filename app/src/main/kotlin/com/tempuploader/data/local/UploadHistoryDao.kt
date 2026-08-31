package com.tempuploader.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UploadHistoryDao {
    @Query("SELECT * FROM upload_history ORDER BY timestamp DESC")
    fun getAll(): Flow<List<UploadHistoryEntity>>

    @Insert
    suspend fun insert(entity: UploadHistoryEntity)

    @Delete
    suspend fun delete(entity: UploadHistoryEntity)

    @Query("DELETE FROM upload_history")
    suspend fun deleteAll()
}
