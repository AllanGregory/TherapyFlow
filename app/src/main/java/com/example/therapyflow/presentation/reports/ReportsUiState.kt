package com.example.therapyflow.presentation.reports

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.ReportSummary
import com.example.therapyflow.domain.model.Workspace
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ReportsUiState(
    val workspaces: List<Workspace> = emptyList(),
    val selectedWorkspace: Workspace? = null,
    val psychologists: List<Psychologist> = emptyList(),
    val selectedPsychologist: Psychologist? = null,
    val patients: List<Patient> = emptyList(),
    val selectedPatient: Patient? = null,
    val startDate: String = monthStart(),
    val endDate: String = today(),
    val summary: ReportSummary? = null,
    val lastGeneratedFile: String? = null,
    val errorMessage: String? = null
)

private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))

private fun today(): String {
    return dateFormat.format(System.currentTimeMillis())
}

private fun monthStart(): String {
    return dateFormat.format(
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }.time
    )
}
