package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.Patient
import kotlinx.coroutines.flow.Flow

interface PatientRepository {
    fun observeByWorkspace(workspaceId: Long): Flow<List<Patient>>
    fun observeByPsychologist(psychologistId: Long): Flow<List<Patient>>
    suspend fun findById(id: Long): Patient?
    suspend fun findByEmail(email: String): Patient?
    suspend fun findByEmailAndActivationCode(email: String, activationCode: String): Patient?
    suspend fun hasActivationCode(activationCode: String): Boolean
    suspend fun save(patient: Patient): Long
    suspend fun delete(patient: Patient)
}
