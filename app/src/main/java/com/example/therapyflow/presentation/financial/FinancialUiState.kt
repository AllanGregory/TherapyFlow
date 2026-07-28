package com.example.therapyflow.presentation.financial

import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.Workspace

data class FinancialUiState(
    val workspaces: List<Workspace> = emptyList(),
    val psychologists: List<Psychologist> = emptyList(),
    val selectedWorkspace: Workspace? = null,
    val selectedPsychologist: Psychologist? = null,
    val startDate: String = "",
    val endDate: String = "",
    val sessions: List<TherapySession> = emptyList(),
    val paidSessions: List<TherapySession> = emptyList(),
    val pendingSessions: List<TherapySession> = emptyList(),
    val totalAmountInCents: Long = 0,
    val paidAmountInCents: Long = 0,
    val pendingAmountInCents: Long = 0
)
