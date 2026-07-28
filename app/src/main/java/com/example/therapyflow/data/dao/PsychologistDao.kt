package com.example.therapyflow.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.therapyflow.data.entity.PsychologistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PsychologistDao {
    @Query("SELECT * FROM psychologists WHERE workspaceId = :workspaceId ORDER BY name")
    fun observeByWorkspace(workspaceId: Long): Flow<List<PsychologistEntity>>

    @Query("SELECT * FROM psychologists WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): PsychologistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(psychologist: PsychologistEntity): Long

    @Update
    suspend fun update(psychologist: PsychologistEntity)

    @Delete
    suspend fun delete(psychologist: PsychologistEntity)
}
