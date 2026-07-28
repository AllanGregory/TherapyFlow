package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.AvailabilityDao
import com.example.therapyflow.data.entity.AvailabilityEntity
import com.example.therapyflow.domain.model.Availability
import com.example.therapyflow.domain.repository.AvailabilityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AvailabilityRepositoryImpl(
    private val availabilityDao: AvailabilityDao
) : AvailabilityRepository {
    override fun observeByPsychologist(psychologistId: Long): Flow<List<Availability>> {
        return availabilityDao.observeByPsychologist(psychologistId).map { availabilities ->
            availabilities.map { it.toDomain() }
        }
    }

    override suspend fun findByPsychologistAndWeekday(psychologistId: Long, weekday: Int): List<Availability> {
        return availabilityDao.findByPsychologistAndWeekday(psychologistId, weekday).map { it.toDomain() }
    }

    override suspend fun findById(id: Long): Availability? {
        return availabilityDao.findById(id)?.toDomain()
    }

    override suspend fun save(availability: Availability): Long {
        return availabilityDao.insert(availability.toEntity())
    }

    override suspend fun delete(availability: Availability) {
        availabilityDao.delete(availability.toEntity())
    }

    private fun Availability.toEntity(): AvailabilityEntity {
        return AvailabilityEntity(
            id = id,
            psychologistId = psychologistId,
            weekday = weekday,
            startMinute = startMinute,
            endMinute = endMinute,
            sessionDurationMinutes = sessionDurationMinutes
        )
    }
}
