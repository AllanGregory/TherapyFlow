package com.example.therapyflow.presentation.patients

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.Workspace

data class PatientsUiState(
    val workspaces: List<Workspace> = emptyList(),
    val psychologists: List<Psychologist> = emptyList(),
    val patients: List<Patient> = emptyList(),
    val selectedWorkspace: Workspace? = null,
    val selectedPsychologist: Psychologist? = null,
    val editingPatient: Patient? = null,
    val name: String = "",
    val phone: String = "",
    val cpf: String = "",
    val email: String = "",
    val address: String = "",
    val birthDate: String = "",
    val notes: String = "",
    val patientPendingActivationCodeRegeneration: Patient? = null,
    val generatedActivationCode: String? = null,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
