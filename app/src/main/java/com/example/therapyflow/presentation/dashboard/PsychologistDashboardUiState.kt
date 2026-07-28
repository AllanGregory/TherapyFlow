package com.example.therapyflow.presentation.dashboard

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.TherapySession

data class PsychologistDashboardUiState(
    val psychologist: Psychologist? = null,
    val todaySessions: List<TherapySession> = emptyList(),
    val upcomingSessions: List<TherapySession> = emptyList(),
    val todayEarningsInCents: Long = 0,
    val monthEarningsInCents: Long = 0,
    val workedMinutes: Int = 0,
    val overduePatients: List<Patient> = emptyList(),
    val emptyMessage: String? = null
)
