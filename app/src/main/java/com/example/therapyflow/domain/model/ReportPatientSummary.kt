package com.example.therapyflow.domain.model

data class ReportPatientSummary(
    val patient: Patient,
    val sessionCount: Int,
    val workedMinutes: Int,
    val totalAmountInCents: Long,
    val paidAmountInCents: Long,
    val pendingAmountInCents: Long
)
