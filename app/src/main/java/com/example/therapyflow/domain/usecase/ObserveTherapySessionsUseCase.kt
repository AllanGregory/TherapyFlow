package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.repository.TherapySessionRepository
import kotlinx.coroutines.flow.Flow

class ObserveTherapySessionsUseCase(
    private val therapySessionRepository: TherapySessionRepository
) {
    operator fun invoke(psychologistId: Long): Flow<List<TherapySession>> {
        return therapySessionRepository.observeByPsychologist(psychologistId)
    }
}
