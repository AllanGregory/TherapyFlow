package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.PatientActivationStatus
import com.example.therapyflow.domain.repository.PatientRepository

class RegeneratePatientActivationCodeUseCase(
    private val patientRepository: PatientRepository,
    private val generatePatientActivationCodeUseCase: GeneratePatientActivationCodeUseCase
) {
    suspend operator fun invoke(
        patientId: Long,
        accessiblePsychologistId: Long?
    ): RegeneratePatientActivationCodeResult {
        val patient = patientRepository.findById(patientId)
            ?: return RegeneratePatientActivationCodeResult.Error("Paciente não encontrado.")

        if (accessiblePsychologistId != null && patient.psychologistId != accessiblePsychologistId) {
            return RegeneratePatientActivationCodeResult.Error("Você não tem permissão para acessar este paciente.")
        }

        if (patient.activationStatus != PatientActivationStatus.PENDING) {
            return RegeneratePatientActivationCodeResult.Error("A conta deste paciente já está ativa.")
        }

        val newCode = generatePatientActivationCodeUseCase()
        patientRepository.save(
            patient.copy(
                activationStatus = PatientActivationStatus.PENDING,
                activationCode = newCode,
                activationCodeCreatedAt = System.currentTimeMillis(),
                activatedAt = null
            )
        )

        return RegeneratePatientActivationCodeResult.Success(newCode)
    }
}

sealed interface RegeneratePatientActivationCodeResult {
    data class Success(val activationCode: String) : RegeneratePatientActivationCodeResult
    data class Error(val message: String) : RegeneratePatientActivationCodeResult
}
