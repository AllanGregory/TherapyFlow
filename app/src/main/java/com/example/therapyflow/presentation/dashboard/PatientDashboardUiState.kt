package com.example.therapyflow.presentation.dashboard

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.TherapySession

data class PatientDashboardUiState(
    val patient: Patient? = null,
    val nextSession: TherapySession? = null,
    val sessionHistory: List<TherapySession> = emptyList(),
    val sessionCount: Int = 0,
    val paidAmountInCents: Long = 0,
    val pendingAmountInCents: Long = 0,
    val financialStatus: String = "Sem dados",
    val newPassword: String = "",
    val newPasswordConfirmation: String = "",
    val passwordMessage: String? = null,
    val passwordErrorMessage: String? = null
)
