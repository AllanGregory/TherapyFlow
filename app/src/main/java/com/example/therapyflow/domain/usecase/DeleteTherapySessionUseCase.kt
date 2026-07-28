package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.repository.TherapySessionRepository

class DeleteTherapySessionUseCase(
    private val therapySessionRepository: TherapySessionRepository
) {
    suspend operator fun invoke(session: TherapySession) {
        therapySessionRepository.delete(session)
    }
}
