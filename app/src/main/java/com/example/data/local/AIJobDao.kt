package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AIJobEntity
import com.example.data.model.AIJobStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface AIJobDao {
    @Query("SELECT * FROM ai_jobs ORDER BY createdAt DESC")
    fun getAllJobs(): Flow<List<AIJobEntity>>

    @Query("SELECT * FROM ai_jobs WHERE status = :status ORDER BY createdAt DESC")
    fun getJobsByStatus(status: AIJobStatus): Flow<List<AIJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: AIJobEntity): Long

    @Update
    suspend fun updateJob(job: AIJobEntity)

    @Query("DELETE FROM ai_jobs WHERE id = :id")
    suspend fun deleteJobById(id: Long)

    @Query("DELETE FROM ai_jobs")
    suspend fun clearAllJobs()
}
