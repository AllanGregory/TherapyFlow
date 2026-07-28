package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.FinancialSummary
import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.repository.TherapySessionRepository
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveFinancialSummaryUseCase(
    private val therapySessionRepository: TherapySessionRepository
) {
    operator fun invoke(
        psychologistId: Long,
        startDate: String,
        endDate: String
    ): Flow<FinancialSummary> {
        val start = parseDate(startDate) ?: 0L
        val end = parseDate(endDate)?.let { it + DAY_IN_MILLIS } ?: Long.MAX_VALUE

        return therapySessionRepository.observeByPsychologist(psychologistId).map { sessions ->
            buildSummary(
                sessions = sessions.filter { it.date in start until end }
            )
        }
    }

    private fun buildSummary(sessions: List<TherapySession>): FinancialSummary {
        val paid = sessions.filter { it.paymentStatus == SessionPaymentStatus.PAID }
        val pending = sessions.filter { it.paymentStatus != SessionPaymentStatus.PAID }

        return FinancialSummary(
            sessions = sessions.sortedWith(compareBy<TherapySession> { it.date }.thenBy { it.startMinute }),
            paidSessions = paid,
            pendingSessions = pending,
            totalAmountInCents = sessions.sumOf { it.priceInCents },
            paidAmountInCents = paid.sumOf { it.priceInCents },
            pendingAmountInCents = pending.sumOf { it.priceInCents }
        )
    }

    private fun parseDate(value: String): Long? {
        val normalized = value.trim()
        if (normalized.isBlank()) return null

        return try {
            dateFormat.parse(normalized)?.time
        } catch (_: ParseException) {
            null
        }
    }

    private companion object {
        const val DAY_IN_MILLIS = 24L * 60L * 60L * 1000L
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
            isLenient = false
        }
    }
}
