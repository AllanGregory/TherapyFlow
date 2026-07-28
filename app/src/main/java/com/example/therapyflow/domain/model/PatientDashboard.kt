package com.example.therapyflow.domain.model

data class PatientDashboard(
    val patient: Patient? = null,
    val nextSession: TherapySession? = null,
    val sessionHistory: List<TherapySession> = emptyList(),
    val sessionCount: Int = 0,
    val paidAmountInCents: Long = 0,
    val pendingAmountInCents: Long = 0,
    val financialStatus: String = "Sem dados"
)
