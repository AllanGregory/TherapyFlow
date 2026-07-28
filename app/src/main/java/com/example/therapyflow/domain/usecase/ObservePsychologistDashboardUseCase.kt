package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.PsychologistDashboard
import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.model.SessionStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.repository.PatientRepository
import com.example.therapyflow.domain.repository.TherapySessionRepository
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObservePsychologistDashboardUseCase(
    private val therapySessionRepository: TherapySessionRepository,
    private val patientRepository: PatientRepository
) {
    operator fun invoke(psychologistId: Long): Flow<PsychologistDashboard> {
        return combine(
            therapySessionRepository.observeByPsychologist(psychologistId),
            patientRepository.observeByPsychologist(psychologistId)
        ) { sessions, patients ->
            buildDashboard(sessions, patients)
        }
    }

    private fun buildDashboard(
        sessions: List<TherapySession>,
        patients: List<Patient>
    ): PsychologistDashboard {
        val todayStart = startOfToday()
        val todayEnd = todayStart + DAY_IN_MILLIS
        val monthStart = startOfMonth()
        val monthEnd = startOfNextMonth()
        val nextMoment = currentAgendaMoment()

        val todaySessions = sessions
            .filter { it.date in todayStart until todayEnd }
            .sortedBy { it.startMinute }

        val upcomingSessions = sessions
            .filter { it.date > nextMoment.date || (it.date == nextMoment.date && it.startMinute >= nextMoment.startMinute) }
            .sortedWith(compareBy<TherapySession> { it.date }.thenBy { it.startMinute })
            .take(5)

        val todayEarnings = todaySessions
            .filter { it.paymentStatus == SessionPaymentStatus.PAID }
            .sumOf { it.priceInCents }

        val monthEarnings = sessions
            .filter { it.date in monthStart until monthEnd && it.paymentStatus == SessionPaymentStatus.PAID }
            .sumOf { it.priceInCents }

        val workedMinutes = todaySessions
            .filter { it.status == SessionStatus.COMPLETED }
            .sumOf { it.durationMinutes }

        val overduePatientIds = sessions
            .filter { it.paymentStatus != SessionPaymentStatus.PAID }
            .map { it.patientId }
            .toSet()

        val overduePatients = patients
            .filter { it.id in overduePatientIds }
            .sortedBy { it.name }

        return PsychologistDashboard(
            todaySessions = todaySessions,
            upcomingSessions = upcomingSessions,
            todayEarningsInCents = todayEarnings,
            monthEarningsInCents = monthEarnings,
            workedMinutes = workedMinutes,
            overduePatients = overduePatients
        )
    }

    private fun startOfToday(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun startOfMonth(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun startOfNextMonth(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, 1)
        }.timeInMillis
    }

    private fun currentAgendaMoment(): AgendaMoment {
        val calendar = Calendar.getInstance()
        val date = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        return AgendaMoment(
            date = date,
            startMinute = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        )
    }

    private data class AgendaMoment(
        val date: Long,
        val startMinute: Int
    )

    private companion object {
        const val DAY_IN_MILLIS = 24L * 60L * 60L * 1000L
    }
}
