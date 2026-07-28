package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.repository.PatientRepository
import kotlinx.coroutines.flow.Flow

class ObservePatientsUseCase(
    private val patientRepository: PatientRepository
) {
    operator fun invoke(psychologistId: Long): Flow<List<Patient>> {
        return patientRepository.observeByPsychologist(psychologistId)
    }
}
