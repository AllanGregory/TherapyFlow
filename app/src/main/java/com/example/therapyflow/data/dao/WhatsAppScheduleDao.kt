package com.example.therapyflow.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.therapyflow.data.entity.WhatsAppScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WhatsAppScheduleDao {
    @Query("SELECT * FROM whatsapp_schedules ORDER BY scheduledDate, patientName")
    fun observeAll(): Flow<List<WhatsAppScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: WhatsAppScheduleEntity): Long

    @Delete
    suspend fun delete(schedule: WhatsAppScheduleEntity)
}
