package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.TherapySessionDao
import com.example.therapyflow.data.entity.TherapySessionEntity
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.repository.TherapySessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TherapySessionRepositoryImpl(
    private val therapySessionDao: TherapySessionDao
) : TherapySessionRepository {
    override fun observeByPsychologist(psychologistId: Long): Flow<List<TherapySession>> {
        return therapySessionDao.observeByPsychologist(psychologistId).map { sessions ->
            sessions.map { it.toDomain() }
        }
    }

    override fun observeByPsychologistAndDate(psychologistId: Long, date: Long): Flow<List<TherapySession>> {
        return therapySessionDao.observeByPsychologistAndDate(psychologistId, date).map { sessions ->
            sessions.map { it.toDomain() }
        }
    }

    override suspend fun findByPsychologistAndDate(psychologistId: Long, date: Long): List<TherapySession> {
        return therapySessionDao.findByPsychologistAndDate(psychologistId, date).map { it.toDomain() }
    }

    override fun observeByPatient(patientId: Long): Flow<List<TherapySession>> {
        return therapySessionDao.observeByPatient(patientId).map { sessions ->
            sessions.map { it.toDomain() }
        }
    }

    override suspend fun findById(id: Long): TherapySession? {
        return therapySessionDao.findById(id)?.toDomain()
    }

    override suspend fun save(session: TherapySession): Long {
        return therapySessionDao.insert(session.toEntity())
    }

    override suspend fun delete(session: TherapySession) {
        therapySessionDao.delete(session.toEntity())
    }

    private fun TherapySession.toEntity(): TherapySessionEntity {
        return TherapySessionEntity(
            id = id,
            patientId = patientId,
            psychologistId = psychologistId,
            date = date,
            startMinute = startMinute,
            durationMinutes = durationMinutes,
            status = status,
            priceInCents = priceInCents,
            paymentStatus = paymentStatus,
            paymentDate = paymentDate,
            notes = notes
        )
    }
}
