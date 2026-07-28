package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.repository.PatientRepository

class DeletePatientUseCase(
    private val patientRepository: PatientRepository
) {
    suspend operator fun invoke(patient: Patient) {
        patientRepository.delete(patient)
    }
}
