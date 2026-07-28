package com.example.therapyflow.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.therapyflow.data.entity.ScheduleBlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleBlockDao {
    @Query("SELECT * FROM schedule_blocks WHERE psychologistId = :psychologistId AND date = :date ORDER BY startMinute")
    fun observeByPsychologistAndDate(psychologistId: Long, date: Long): Flow<List<ScheduleBlockEntity>>

    @Query("SELECT * FROM schedule_blocks WHERE psychologistId = :psychologistId AND date = :date ORDER BY startMinute")
    suspend fun findByPsychologistAndDate(psychologistId: Long, date: Long): List<ScheduleBlockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(block: ScheduleBlockEntity): Long

    @Delete
    suspend fun delete(block: ScheduleBlockEntity)
}
