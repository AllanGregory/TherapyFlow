package com.example.therapyflow.domain.model

data class FinancialSummary(
    val sessions: List<TherapySession> = emptyList(),
    val paidSessions: List<TherapySession> = emptyList(),
    val pendingSessions: List<TherapySession> = emptyList(),
    val totalAmountInCents: Long = 0,
    val paidAmountInCents: Long = 0,
    val pendingAmountInCents: Long = 0
)
