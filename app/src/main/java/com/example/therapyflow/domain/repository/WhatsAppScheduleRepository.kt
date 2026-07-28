package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.WhatsAppSchedule
import kotlinx.coroutines.flow.Flow

interface WhatsAppScheduleRepository {
    fun observeAll(): Flow<List<WhatsAppSchedule>>
    suspend fun save(schedule: WhatsAppSchedule): Long
    suspend fun delete(schedule: WhatsAppSchedule)
}
