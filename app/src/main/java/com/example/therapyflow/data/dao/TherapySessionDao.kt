package com.example.therapyflow.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.therapyflow.data.entity.TherapySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TherapySessionDao {
    @Query("SELECT * FROM sessions WHERE psychologistId = :psychologistId ORDER BY date, startMinute")
    fun observeByPsychologist(psychologistId: Long): Flow<List<TherapySessionEntity>>

    @Query("SELECT * FROM sessions WHERE psychologistId = :psychologistId AND date = :date ORDER BY startMinute")
    fun observeByPsychologistAndDate(psychologistId: Long, date: Long): Flow<List<TherapySessionEntity>>

    @Query("SELECT * FROM sessions WHERE psychologistId = :psychologistId AND date = :date ORDER BY startMinute")
    suspend fun findByPsychologistAndDate(psychologistId: Long, date: Long): List<TherapySessionEntity>

    @Query("SELECT * FROM sessions WHERE patientId = :patientId ORDER BY date DESC, startMinute DESC")
    fun observeByPatient(patientId: Long): Flow<List<TherapySessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): TherapySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: TherapySessionEntity): Long

    @Update
    suspend fun update(session: TherapySessionEntity)

    @Delete
    suspend fun delete(session: TherapySessionEntity)
}
