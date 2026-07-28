package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.repository.PatientRepository
import kotlin.random.Random

class GeneratePatientActivationCodeUseCase(
    private val patientRepository: PatientRepository
) {
    suspend operator fun invoke(): String {
        repeat(MAX_ATTEMPTS) {
            val code = Random.nextInt(100000, 999999).toString()
            if (!patientRepository.hasActivationCode(code)) {
                return code
            }
        }
        error("Não foi possível gerar um código de ativação.")
    }

    private companion object {
        const val MAX_ATTEMPTS = 20
    }
}
