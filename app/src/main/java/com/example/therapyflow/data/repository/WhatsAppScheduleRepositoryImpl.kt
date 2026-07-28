package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.WhatsAppScheduleDao
import com.example.therapyflow.data.entity.WhatsAppScheduleEntity
import com.example.therapyflow.domain.model.WhatsAppSchedule
import com.example.therapyflow.domain.repository.WhatsAppScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WhatsAppScheduleRepositoryImpl(
    private val whatsAppScheduleDao: WhatsAppScheduleDao
) : WhatsAppScheduleRepository {
    override fun observeAll(): Flow<List<WhatsAppSchedule>> {
        return whatsAppScheduleDao.observeAll().map { schedules ->
            schedules.map { it.toDomain() }
        }
    }

    override suspend fun save(schedule: WhatsAppSchedule): Long {
        return whatsAppScheduleDao.insert(schedule.toEntity())
    }

    override suspend fun delete(schedule: WhatsAppSchedule) {
        whatsAppScheduleDao.delete(schedule.toEntity())
    }

    private fun WhatsAppSchedule.toEntity(): WhatsAppScheduleEntity {
        return WhatsAppScheduleEntity(
            id = id,
            patientId = patientId,
            patientName = patientName,
            phone = phone,
            message = message,
            scheduledDate = scheduledDate,
            recurrence = recurrence,
            chargeAfterDays = chargeAfterDays,
            createdAt = createdAt
        )
    }
}
