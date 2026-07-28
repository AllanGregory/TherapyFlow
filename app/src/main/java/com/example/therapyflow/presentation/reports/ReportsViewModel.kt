package com.example.therapyflow.presentation.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.usecase.BuildReportSummaryUseCase
import com.example.therapyflow.domain.usecase.ExportIrReceiptUseCase
import com.example.therapyflow.domain.usecase.ExportReportCsvUseCase
import com.example.therapyflow.domain.usecase.ExportReportPdfUseCase
import com.example.therapyflow.domain.usecase.ObserveFinancialSummaryUseCase
import com.example.therapyflow.domain.usecase.ObservePatientsUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistsUseCase
import com.example.therapyflow.domain.usecase.ObserveWorkspacesUseCase
import com.example.therapyflow.ui.components.maskDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReportsViewModel(
    private val observeWorkspacesUseCase: ObserveWorkspacesUseCase,
    private val observePsychologistsUseCase: ObservePsychologistsUseCase,
    private val observePatientsUseCase: ObservePatientsUseCase,
    private val observeFinancialSummaryUseCase: ObserveFinancialSummaryUseCase,
    private val buildReportSummaryUseCase: BuildReportSummaryUseCase,
    private val exportReportCsvUseCase: ExportReportCsvUseCase,
    private val exportReportPdfUseCase: ExportReportPdfUseCase,
    private val exportIrReceiptUseCase: ExportIrReceiptUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    private var psychologistsJob: Job? = null
    private var patientsJob: Job? = null
    private var summaryJob: Job? = null

    init {
        viewModelScope.launch {
            observeWorkspacesUseCase().collect { workspaces ->
                val selected = _uiState.value.selectedWorkspace?.let { current ->
                    workspaces.firstOrNull { it.id == current.id }
                } ?: workspaces.firstOrNull()

                _uiState.update {
                    it.copy(
                        workspaces = workspaces,
                        selectedWorkspace = selected
                    )
                }
                observePsychologists(selected?.id)
            }
        }
    }

    fun selectWorkspace(workspace: Workspace) {
        _uiState.update {
            it.copy(
                selectedWorkspace = workspace,
                selectedPsychologist = null,
                selectedPatient = null,
                psychologists = emptyList(),
                patients = emptyList(),
                summary = null
            )
        }
        observePsychologists(workspace.id)
    }

    fun selectPsychologist(psychologist: Psychologist) {
        _uiState.update {
            it.copy(
                selectedPsychologist = psychologist,
                selectedPatient = null,
                patients = emptyList()
            )
        }
        observePatients(psychologist.id)
        observeSummary(psychologist.id)
    }

    fun selectPatient(patient: Patient) {
        _uiState.update { it.copy(selectedPatient = patient, errorMessage = null) }
    }

    fun onStartDateChanged(value: String) {
        _uiState.update { it.copy(startDate = maskDate(value), errorMessage = null) }
        _uiState.value.selectedPsychologist?.let { observeSummary(it.id) }
    }

    fun onEndDateChanged(value: String) {
        _uiState.update { it.copy(endDate = maskDate(value), errorMessage = null) }
        _uiState.value.selectedPsychologist?.let { observeSummary(it.id) }
    }

    fun exportCsv() {
        val summary = _uiState.value.summary ?: return setError("Selecione um psicólogo.")

        viewModelScope.launch {
            _uiState.update {
                it.copy(lastGeneratedFile = exportReportCsvUseCase(summary), errorMessage = null)
            }
        }
    }

    fun exportPdf() {
        val summary = _uiState.value.summary ?: return setError("Selecione um psicólogo.")

        viewModelScope.launch {
            _uiState.update {
                it.copy(lastGeneratedFile = exportReportPdfUseCase(summary), errorMessage = null)
            }
        }
    }

    fun exportIrReceipt() {
        val state = _uiState.value
        val summary = state.summary ?: return setError("Selecione um psicólogo.")
        val patient = state.selectedPatient ?: return setError("Selecione um paciente para o recibo.")

        viewModelScope.launch {
            _uiState.update {
                it.copy(lastGeneratedFile = exportIrReceiptUseCase(summary, patient), errorMessage = null)
            }
        }
    }

    private fun observePsychologists(workspaceId: Long?) {
        psychologistsJob?.cancel()
        patientsJob?.cancel()
        summaryJob?.cancel()

        if (workspaceId == null || workspaceId <= 0) return

        psychologistsJob = viewModelScope.launch {
            observePsychologistsUseCase(workspaceId).collect { psychologists ->
                val selected = _uiState.value.selectedPsychologist?.let { current ->
                    psychologists.firstOrNull { it.id == current.id }
                } ?: psychologists.firstOrNull()

                _uiState.update {
                    it.copy(
                        psychologists = psychologists,
                        selectedPsychologist = selected
                    )
                }
                observePatients(selected?.id)
                observeSummary(selected?.id)
            }
        }
    }

    private fun observePatients(psychologistId: Long?) {
        patientsJob?.cancel()

        if (psychologistId == null || psychologistId <= 0) return

        patientsJob = viewModelScope.launch {
            observePatientsUseCase(psychologistId).collect { patients ->
                val selected = _uiState.value.selectedPatient?.let { current ->
                    patients.firstOrNull { it.id == current.id }
                } ?: patients.firstOrNull()

                _uiState.update {
                    it.copy(
                        patients = patients,
                        selectedPatient = selected
                    )
                }
                rebuildSummary()
            }
        }
    }

    private fun observeSummary(psychologistId: Long?) {
        summaryJob?.cancel()

        if (psychologistId == null || psychologistId <= 0) {
            _uiState.update { it.copy(summary = null) }
            return
        }

        summaryJob = viewModelScope.launch {
            val state = _uiState.value
            observeFinancialSummaryUseCase(
                psychologistId = psychologistId,
                startDate = state.startDate,
                endDate = state.endDate
            ).collect { financialSummary ->
                _uiState.update {
                    it.copy(
                        summary = buildReportSummaryUseCase(
                            workspaceName = it.selectedWorkspace?.name.orEmpty(),
                            psychologistName = it.selectedPsychologist?.name.orEmpty(),
                            startDate = it.startDate,
                            endDate = it.endDate,
                            sessions = financialSummary.sessions,
                            patients = it.patients
                        )
                    )
                }
            }
        }
    }

    private fun rebuildSummary() {
        val state = _uiState.value
        val currentSummary = state.summary ?: return

        _uiState.update {
            it.copy(
                summary = buildReportSummaryUseCase(
                    workspaceName = it.selectedWorkspace?.name.orEmpty(),
                    psychologistName = it.selectedPsychologist?.name.orEmpty(),
                    startDate = it.startDate,
                    endDate = it.endDate,
                    sessions = currentSummary.sessions,
                    patients = it.patients
                )
            )
        }
    }

    private fun setError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }
}
