package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.PatientDashboard
import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.model.SessionStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.repository.PatientRepository
import com.example.therapyflow.domain.repository.TherapySessionRepository
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ObservePatientDashboardUseCase(
    private val patientRepository: PatientRepository,
    private val therapySessionRepository: TherapySessionRepository
) {
    operator fun invoke(user: User): Flow<PatientDashboard> {
        return patientRepository.observeByWorkspace(user.workspaceId).flatMapLatest { patients ->
            val patient = findPatient(user = user, patients = patients)

            if (patient == null) {
                flowOf(
                    PatientDashboard(
                        financialStatus = "Paciente nao encontrado"
                    )
                )
            } else {
                therapySessionRepository.observeByPatient(patient.id).map { sessions ->
                    buildDashboard(patient = patient, sessions = sessions)
                }
            }
        }
    }

    suspend fun confirmPresence(session: TherapySession) {
        if (!canUpdatePresence(session)) return
        therapySessionRepository.save(session.copy(status = SessionStatus.CONFIRMED))
    }

    suspend fun cancelPresence(session: TherapySession) {
        if (!canUpdatePresence(session)) return
        therapySessionRepository.save(session.copy(status = SessionStatus.CANCELED))
    }

    private fun findPatient(user: User, patients: List<Patient>): Patient? {
        return patients.firstOrNull { it.email.equals(user.email, ignoreCase = true) }
            ?: patients.firstOrNull { it.name.equals(user.name, ignoreCase = true) }
    }

    private fun buildDashboard(
        patient: Patient,
        sessions: List<TherapySession>
    ): PatientDashboard {
        val currentMoment = currentAgendaMoment()
        val orderedSessions = sessions.sortedWith(
            compareByDescending<TherapySession> { it.date }.thenByDescending { it.startMinute }
        )

        val nextSession = sessions
            .filter { it.date > currentMoment.date || (it.date == currentMoment.date && it.startMinute >= currentMoment.startMinute) }
            .minWithOrNull(compareBy<TherapySession> { it.date }.thenBy { it.startMinute })

        val paidAmount = sessions
            .filter { it.paymentStatus == SessionPaymentStatus.PAID }
            .sumOf { it.priceInCents }

        val pendingAmount = sessions
            .filter { it.paymentStatus != SessionPaymentStatus.PAID }
            .sumOf { it.priceInCents }

        return PatientDashboard(
            patient = patient,
            nextSession = nextSession,
            sessionHistory = orderedSessions,
            sessionCount = sessions.size,
            paidAmountInCents = paidAmount,
            pendingAmountInCents = pendingAmount,
            financialStatus = if (pendingAmount > 0) "Pendencias financeiras" else "Em dia"
        )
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

    private fun canUpdatePresence(session: TherapySession): Boolean {
        val currentMoment = currentAgendaMoment()
        return session.date == currentMoment.date && session.startMinute > currentMoment.startMinute
    }

    private data class AgendaMoment(
        val date: Long,
        val startMinute: Int
    )
}
