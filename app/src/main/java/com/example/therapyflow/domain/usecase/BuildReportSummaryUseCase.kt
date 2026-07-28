package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.ReportPatientSummary
import com.example.therapyflow.domain.model.ReportSummary
import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.model.TherapySession

class BuildReportSummaryUseCase {
    operator fun invoke(
        workspaceName: String,
        psychologistName: String,
        startDate: String,
        endDate: String,
        sessions: List<TherapySession>,
        patients: List<Patient>
    ): ReportSummary {
        val patientsById = patients.associateBy { it.id }
        val patientSummaries = sessions
            .groupBy { it.patientId }
            .mapNotNull { (patientId, patientSessions) ->
                val patient = patientsById[patientId] ?: return@mapNotNull null
                ReportPatientSummary(
                    patient = patient,
                    sessionCount = patientSessions.size,
                    workedMinutes = patientSessions.sumOf { it.durationMinutes },
                    totalAmountInCents = patientSessions.sumOf { it.priceInCents },
                    paidAmountInCents = patientSessions
                        .filter { it.paymentStatus == SessionPaymentStatus.PAID }
                        .sumOf { it.priceInCents },
                    pendingAmountInCents = patientSessions
                        .filter { it.paymentStatus != SessionPaymentStatus.PAID }
                        .sumOf { it.priceInCents }
                )
            }
            .sortedBy { it.patient.name }

        return ReportSummary(
            workspaceName = workspaceName,
            psychologistName = psychologistName,
            startDate = startDate,
            endDate = endDate,
            sessions = sessions,
            patientSummaries = patientSummaries,
            totalAmountInCents = sessions.sumOf { it.priceInCents },
            paidAmountInCents = sessions
                .filter { it.paymentStatus == SessionPaymentStatus.PAID }
                .sumOf { it.priceInCents },
            pendingAmountInCents = sessions
                .filter { it.paymentStatus != SessionPaymentStatus.PAID }
                .sumOf { it.priceInCents },
            workedMinutes = sessions.sumOf { it.durationMinutes }
        )
    }
}
