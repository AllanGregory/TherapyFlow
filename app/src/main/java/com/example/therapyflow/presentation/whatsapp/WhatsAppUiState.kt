package com.example.therapyflow.presentation.whatsapp

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.WhatsAppRecurrence
import com.example.therapyflow.domain.model.WhatsAppSchedule
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.usecase.WhatsAppMessageDraft
import java.text.SimpleDateFormat
import java.util.Locale

data class WhatsAppUiState(
    val workspaces: List<Workspace> = emptyList(),
    val selectedWorkspace: Workspace? = null,
    val psychologists: List<Psychologist> = emptyList(),
    val selectedPsychologist: Psychologist? = null,
    val patients: List<Patient> = emptyList(),
    val selectedPatient: Patient? = null,
    val sessions: List<TherapySession> = emptyList(),
    val schedules: List<WhatsAppSchedule> = emptyList(),
    val manualPatientName: String = "",
    val manualPhone: String = "",
    val individualMessage: String = "Ola, tudo bem? Passando para falar sobre seu atendimento.",
    val scheduleDate: String = today(),
    val scheduleMessage: String = "Ola, tudo bem? Este e um lembrete do seu atendimento.",
    val recurrence: String = WhatsAppRecurrence.NONE,
    val chargeAfterDays: String = "3",
    val individualDraft: WhatsAppMessageDraft? = null,
    val todayDrafts: List<WhatsAppMessageDraft> = emptyList(),
    val chargeDrafts: List<WhatsAppMessageDraft> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

private fun today(): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(System.currentTimeMillis())
}
