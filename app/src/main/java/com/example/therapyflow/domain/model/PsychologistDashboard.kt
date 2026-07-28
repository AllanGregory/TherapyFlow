package com.example.therapyflow.domain.model

data class PsychologistDashboard(
    val todaySessions: List<TherapySession> = emptyList(),
    val upcomingSessions: List<TherapySession> = emptyList(),
    val todayEarningsInCents: Long = 0,
    val monthEarningsInCents: Long = 0,
    val workedMinutes: Int = 0,
    val overduePatients: List<Patient> = emptyList()
)
