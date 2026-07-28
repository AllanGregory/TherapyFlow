package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.ScheduleBlock
import kotlinx.coroutines.flow.Flow

interface ScheduleBlockRepository {
    fun observeByPsychologistAndDate(psychologistId: Long, date: Long): Flow<List<ScheduleBlock>>
    suspend fun findByPsychologistAndDate(psychologistId: Long, date: Long): List<ScheduleBlock>
    suspend fun save(block: ScheduleBlock): Long
    suspend fun delete(block: ScheduleBlock)
}
