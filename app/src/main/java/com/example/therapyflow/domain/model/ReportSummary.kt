package com.example.therapyflow.domain.model

data class ReportSummary(
    val workspaceName: String,
    val psychologistName: String,
    val startDate: String,
    val endDate: String,
    val sessions: List<TherapySession>,
    val patientSummaries: List<ReportPatientSummary>,
    val totalAmountInCents: Long,
    val paidAmountInCents: Long,
    val pendingAmountInCents: Long,
    val workedMinutes: Int
) {
    val sessionCount: Int = sessions.size
    val patientCount: Int = patientSummaries.size
}
