package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.repository.PsychologistRepository

class DeletePsychologistUseCase(
    private val psychologistRepository: PsychologistRepository
) {
    suspend operator fun invoke(psychologist: Psychologist) {
        psychologistRepository.delete(psychologist)
    }
}
