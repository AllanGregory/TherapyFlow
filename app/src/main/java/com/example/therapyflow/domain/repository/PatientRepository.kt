package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.Patient
import kotlinx.coroutines.flow.Flow

interface PatientRepository {
    fun observeByWorkspace(workspaceId: Long): Flow<List<Patient>>
    fun observeByPsychologist(psychologistId: Long): Flow<List<Patient>>
    suspend fun findById(id: Long): Patient?
    suspend fun save(patient: Patient): Long
    suspend fun delete(patient: Patient)
}
