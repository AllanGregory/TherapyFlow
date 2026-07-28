package com.example.therapyflow.presentation.sessions

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.SessionStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.Workspace

data class SessionsUiState(
    val workspaces: List<Workspace> = emptyList(),
    val psychologists: List<Psychologist> = emptyList(),
    val patients: List<Patient> = emptyList(),
    val sessions: List<TherapySession> = emptyList(),
    val selectedWorkspace: Workspace? = null,
    val selectedPsychologist: Psychologist? = null,
    val selectedPatient: Patient? = null,
    val editingSession: TherapySession? = null,
    val date: String = "",
    val time: String = "",
    val duration: String = "50",
    val price: String = "",
    val defaultDuration: String = "50",
    val defaultPrice: String = "",
    val status: String = SessionStatus.SCHEDULED,
    val isPaid: Boolean = false,
    val notes: String = "",
    val errorMessage: String? = null
)
