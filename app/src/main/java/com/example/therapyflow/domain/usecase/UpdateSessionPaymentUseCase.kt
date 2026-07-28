package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.repository.TherapySessionRepository

class UpdateSessionPaymentUseCase(
    private val therapySessionRepository: TherapySessionRepository
) {
    suspend operator fun invoke(session: TherapySession, isPaid: Boolean) {
        therapySessionRepository.save(
            session.copy(
                paymentStatus = if (isPaid) SessionPaymentStatus.PAID else SessionPaymentStatus.PENDING,
                paymentDate = if (isPaid) System.currentTimeMillis() else null
            )
        )
    }
}
