package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.PatientDao
import com.example.therapyflow.data.entity.PatientEntity
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.repository.PatientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PatientRepositoryImpl(
    private val patientDao: PatientDao
) : PatientRepository {
    override fun observeByWorkspace(workspaceId: Long): Flow<List<Patient>> {
        return patientDao.observeByWorkspace(workspaceId).map { patients ->
            patients.map { it.toDomain() }
        }
    }

    override fun observeByPsychologist(psychologistId: Long): Flow<List<Patient>> {
        return patientDao.observeByPsychologist(psychologistId).map { patients ->
            patients.map { it.toDomain() }
        }
    }

    override suspend fun findById(id: Long): Patient? {
        return patientDao.findById(id)?.toDomain()
    }

    override suspend fun save(patient: Patient): Long {
        return patientDao.insert(patient.toEntity())
    }

    override suspend fun delete(patient: Patient) {
        patientDao.delete(patient.toEntity())
    }

    private fun Patient.toEntity(): PatientEntity {
        return PatientEntity(
            id = id,
            workspaceId = workspaceId,
            psychologistId = psychologistId,
            name = name,
            phone = phone,
            email = email,
            cpf = cpf,
            birthDate = birthDate,
            address = address,
            notes = notes
        )
    }
}
