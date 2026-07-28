package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.TherapySession
import kotlinx.coroutines.flow.Flow

interface TherapySessionRepository {
    fun observeByPsychologist(psychologistId: Long): Flow<List<TherapySession>>
    fun observeByPsychologistAndDate(psychologistId: Long, date: Long): Flow<List<TherapySession>>
    suspend fun findByPsychologistAndDate(psychologistId: Long, date: Long): List<TherapySession>
    fun observeByPatient(patientId: Long): Flow<List<TherapySession>>
    suspend fun findById(id: Long): TherapySession?
    suspend fun save(session: TherapySession): Long
    suspend fun delete(session: TherapySession)
}
