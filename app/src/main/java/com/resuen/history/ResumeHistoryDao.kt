package com.resuen.history

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ResumeHistoryDao {

    @Query("SELECT * FROM resume_history ORDER BY dateEnhanced DESC")
    fun getAllHistory(): Flow<List<ResumeHistory>>

    @Query("SELECT * FROM resume_history WHERE id = :id LIMIT 1")
    suspend fun getHistoryById(id: Int): ResumeHistory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: ResumeHistory): Long

    @Delete
    suspend fun deleteHistory(history: ResumeHistory)

    @Query("DELETE FROM resume_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Int)

    @Query("DELETE FROM resume_history")
    suspend fun clearAllHistory()
}
