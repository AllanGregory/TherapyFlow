package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.Availability
import kotlinx.coroutines.flow.Flow

interface AvailabilityRepository {
    fun observeByPsychologist(psychologistId: Long): Flow<List<Availability>>
    suspend fun findByPsychologistAndWeekday(psychologistId: Long, weekday: Int): List<Availability>
    suspend fun findById(id: Long): Availability?
    suspend fun save(availability: Availability): Long
    suspend fun delete(availability: Availability)
}
