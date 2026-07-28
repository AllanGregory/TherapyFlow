package com.example.therapyflow.presentation.whatsapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.WhatsAppRecurrence
import com.example.therapyflow.domain.model.WhatsAppSchedule
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.usecase.BuildWhatsAppMessagesUseCase
import com.example.therapyflow.domain.usecase.DeleteWhatsAppScheduleUseCase
import com.example.therapyflow.domain.usecase.ObservePatientsUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistsUseCase
import com.example.therapyflow.domain.usecase.ObserveTherapySessionsUseCase
import com.example.therapyflow.domain.usecase.ObserveWhatsAppSchedulesUseCase
import com.example.therapyflow.domain.usecase.ObserveWorkspacesUseCase
import com.example.therapyflow.domain.usecase.SaveWhatsAppScheduleResult
import com.example.therapyflow.domain.usecase.SaveWhatsAppScheduleUseCase
import com.example.therapyflow.domain.util.normalizeBrazilianPhone
import com.example.therapyflow.ui.components.maskDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WhatsAppViewModel(
    private val observeWorkspacesUseCase: ObserveWorkspacesUseCase,
    private val observePsychologistsUseCase: ObservePsychologistsUseCase,
    private val observePatientsUseCase: ObservePatientsUseCase,
    private val observeTherapySessionsUseCase: ObserveTherapySessionsUseCase,
    private val observeWhatsAppSchedulesUseCase: ObserveWhatsAppSchedulesUseCase,
    private val saveWhatsAppScheduleUseCase: SaveWhatsAppScheduleUseCase,
    private val deleteWhatsAppScheduleUseCase: DeleteWhatsAppScheduleUseCase,
    private val buildWhatsAppMessagesUseCase: BuildWhatsAppMessagesUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(WhatsAppUiState())
    val uiState: StateFlow<WhatsAppUiState> = _uiState.asStateFlow()

    private var psychologistsJob: Job? = null
    private var patientsJob: Job? = null
    private var sessionsJob: Job? = null

    init {
        viewModelScope.launch {
            observeWorkspacesUseCase().collect { workspaces ->
                val current = _uiState.value.selectedWorkspace
                val selected = current?.let { workspace ->
                    workspaces.firstOrNull { it.id == workspace.id }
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

        viewModelScope.launch {
            observeWhatsAppSchedulesUseCase().collect { schedules ->
                _uiState.update { it.copy(schedules = schedules) }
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
                sessions = emptyList()
            )
        }
        observePsychologists(workspace.id)
    }

    fun selectPsychologist(psychologist: Psychologist) {
        _uiState.update {
            it.copy(
                selectedPsychologist = psychologist,
                selectedPatient = null,
                patients = emptyList(),
                sessions = emptyList()
            )
        }
        observePatients(psychologist.id)
        observeSessions(psychologist.id)
    }

    fun selectPatient(patient: Patient) {
        _uiState.update {
            it.copy(
                selectedPatient = patient,
                manualPatientName = patient.name,
                manualPhone = normalizeBrazilianPhone(patient.phone),
                errorMessage = null,
                successMessage = null
            )
        }
        rebuildDrafts()
    }

    fun onManualPatientNameChanged(value: String) {
        _uiState.update { it.copy(manualPatientName = value, selectedPatient = null) }
        rebuildDrafts()
    }

    fun onManualPhoneChanged(value: String) {
        _uiState.update { it.copy(manualPhone = normalizeBrazilianPhone(value), selectedPatient = null) }
        rebuildDrafts()
    }

    fun onIndividualMessageChanged(value: String) {
        _uiState.update { it.copy(individualMessage = value) }
        rebuildDrafts()
    }

    fun onScheduleDateChanged(value: String) {
        _uiState.update { it.copy(scheduleDate = maskDate(value), errorMessage = null, successMessage = null) }
    }

    fun onScheduleMessageChanged(value: String) {
        _uiState.update { it.copy(scheduleMessage = value, errorMessage = null, successMessage = null) }
    }

    fun onRecurrenceChanged(value: String) {
        _uiState.update { it.copy(recurrence = value) }
    }

    fun onChargeAfterDaysChanged(value: String) {
        _uiState.update { it.copy(chargeAfterDays = value) }
        rebuildDrafts()
    }

    fun saveSchedule() {
        val state = _uiState.value

        viewModelScope.launch {
            val result = saveWhatsAppScheduleUseCase(
                patient = state.selectedPatient,
                phone = state.manualPhone,
                patientName = state.manualPatientName,
                message = state.scheduleMessage,
                scheduledDate = state.scheduleDate,
                recurrence = state.recurrence,
                chargeAfterDays = state.chargeAfterDays
            )

            when (result) {
                SaveWhatsAppScheduleResult.Success -> {
                    _uiState.update {
                        it.copy(
                            successMessage = "Agendamento salvo.",
                            errorMessage = null
                        )
                    }
                }

                is SaveWhatsAppScheduleResult.Error -> {
                    _uiState.update {
                        it.copy(
                            errorMessage = result.message,
                            successMessage = null
                        )
                    }
                }
            }
        }
    }

    fun deleteSchedule(schedule: WhatsAppSchedule) {
        viewModelScope.launch {
            deleteWhatsAppScheduleUseCase(schedule)
        }
    }

    private fun observePsychologists(workspaceId: Long?) {
        psychologistsJob?.cancel()
        patientsJob?.cancel()
        sessionsJob?.cancel()

        if (workspaceId == null || workspaceId <= 0) return

        psychologistsJob = viewModelScope.launch {
            observePsychologistsUseCase(workspaceId).collect { psychologists ->
                val current = _uiState.value.selectedPsychologist
                val selected = current?.let { psychologist ->
                    psychologists.firstOrNull { it.id == psychologist.id }
                } ?: psychologists.firstOrNull()

                _uiState.update {
                    it.copy(
                        psychologists = psychologists,
                        selectedPsychologist = selected
                    )
                }
                observePatients(selected?.id)
                observeSessions(selected?.id)
            }
        }
    }

    private fun observePatients(psychologistId: Long?) {
        patientsJob?.cancel()

        if (psychologistId == null || psychologistId <= 0) return

        patientsJob = viewModelScope.launch {
            observePatientsUseCase(psychologistId).collect { patients ->
                val current = _uiState.value.selectedPatient
                val selected = current?.let { patient ->
                    patients.firstOrNull { it.id == patient.id }
                }

                _uiState.update {
                    it.copy(
                        patients = patients,
                        selectedPatient = selected
                    )
                }
                rebuildDrafts()
            }
        }
    }

    private fun observeSessions(psychologistId: Long?) {
        sessionsJob?.cancel()

        if (psychologistId == null || psychologistId <= 0) return

        sessionsJob = viewModelScope.launch {
            observeTherapySessionsUseCase(psychologistId).collect { sessions ->
                _uiState.update { it.copy(sessions = sessions) }
                rebuildDrafts()
            }
        }
    }

    private fun rebuildDrafts() {
        val state = _uiState.value
        val days = state.chargeAfterDays.toIntOrNull() ?: 0

        _uiState.update {
            it.copy(
                individualDraft = buildWhatsAppMessagesUseCase.individual(
                    patient = state.selectedPatient,
                    fallbackPhone = state.manualPhone,
                    message = state.individualMessage
                ),
                todayDrafts = buildWhatsAppMessagesUseCase.todayAppointments(
                    sessions = state.sessions,
                    patients = state.patients
                ),
                chargeDrafts = buildWhatsAppMessagesUseCase.overdueCharges(
                    sessions = state.sessions,
                    patients = state.patients,
                    afterDays = days.coerceAtLeast(0)
                )
            )
        }
    }

    companion object {
        val recurrences = listOf(
            WhatsAppRecurrence.NONE,
            WhatsAppRecurrence.DAILY,
            WhatsAppRecurrence.WEEKLY,
            WhatsAppRecurrence.MONTHLY
        )
    }
}
