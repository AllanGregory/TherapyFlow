package com.example.therapyflow.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.therapyflow.data.entity.AvailabilityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AvailabilityDao {
    @Query("SELECT * FROM availabilities WHERE psychologistId = :psychologistId ORDER BY weekday, startMinute")
    fun observeByPsychologist(psychologistId: Long): Flow<List<AvailabilityEntity>>

    @Query("SELECT * FROM availabilities WHERE psychologistId = :psychologistId AND weekday = :weekday ORDER BY startMinute")
    suspend fun findByPsychologistAndWeekday(psychologistId: Long, weekday: Int): List<AvailabilityEntity>

    @Query("SELECT * FROM availabilities WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): AvailabilityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(availability: AvailabilityEntity): Long

    @Update
    suspend fun update(availability: AvailabilityEntity)

    @Delete
    suspend fun delete(availability: AvailabilityEntity)
}
