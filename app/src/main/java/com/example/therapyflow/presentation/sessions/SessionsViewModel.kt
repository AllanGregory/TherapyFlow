package com.example.therapyflow.presentation.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.model.SessionStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.usecase.DeleteTherapySessionUseCase
import com.example.therapyflow.domain.usecase.ObserveAppSettingsUseCase
import com.example.therapyflow.domain.usecase.ObservePatientsUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistsUseCase
import com.example.therapyflow.domain.usecase.ObserveTherapySessionsUseCase
import com.example.therapyflow.domain.usecase.ObserveWorkspacesUseCase
import com.example.therapyflow.domain.usecase.SaveTherapySessionResult
import com.example.therapyflow.domain.usecase.SaveTherapySessionUseCase
import com.example.therapyflow.ui.components.maskDate
import com.example.therapyflow.ui.components.maskMoney
import com.example.therapyflow.ui.components.maskTime
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SessionsViewModel(
    private val observeWorkspacesUseCase: ObserveWorkspacesUseCase,
    private val observePsychologistsUseCase: ObservePsychologistsUseCase,
    private val observePatientsUseCase: ObservePatientsUseCase,
    private val observeTherapySessionsUseCase: ObserveTherapySessionsUseCase,
    private val saveTherapySessionUseCase: SaveTherapySessionUseCase,
    private val deleteTherapySessionUseCase: DeleteTherapySessionUseCase,
    private val observeAppSettingsUseCase: ObserveAppSettingsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SessionsUiState())
    val uiState: StateFlow<SessionsUiState> = _uiState.asStateFlow()

    private var psychologistsJob: Job? = null
    private var patientsJob: Job? = null
    private var sessionsJob: Job? = null

    init {
        viewModelScope.launch {
            observeWorkspacesUseCase().collect { workspaces ->
                val selected = _uiState.value.selectedWorkspace
                val nextSelected = selected?.let { current ->
                    workspaces.firstOrNull { it.id == current.id }
                } ?: workspaces.firstOrNull()

                _uiState.update {
                    it.copy(
                        workspaces = workspaces,
                        selectedWorkspace = nextSelected
                    )
                }
                observePsychologists(nextSelected?.id)
            }
        }
        viewModelScope.launch {
            observeAppSettingsUseCase().collect { settings ->
                _uiState.update {
                    it.copy(
                        defaultDuration = settings.defaultSessionDurationMinutes.toString(),
                        defaultPrice = formatPriceInput(settings.defaultSessionValueInCents),
                        duration = if (it.editingSession == null && it.duration == it.defaultDuration) {
                            settings.defaultSessionDurationMinutes.toString()
                        } else {
                            it.duration
                        },
                        price = if (it.editingSession == null && it.price == it.defaultPrice) {
                            formatPriceInput(settings.defaultSessionValueInCents)
                        } else {
                            it.price
                        }
                    )
                }
            }
        }
    }

    fun selectWorkspace(workspace: Workspace) {
        _uiState.update {
            it.copy(
                selectedWorkspace = workspace,
                selectedPsychologist = null,
                selectedPatient = null,
                patients = emptyList(),
                sessions = emptyList(),
                errorMessage = null
            )
        }
        clearForm()
        observePsychologists(workspace.id)
    }

    fun selectPsychologist(psychologist: Psychologist) {
        _uiState.update {
            it.copy(
                selectedPsychologist = psychologist,
                selectedPatient = null,
                sessions = emptyList(),
                errorMessage = null
            )
        }
        clearForm()
        observePatients(psychologist.id)
        observeSessions(psychologist.id)
    }

    fun selectPatient(patient: Patient) {
        _uiState.update {
            it.copy(
                selectedPatient = patient,
                errorMessage = null
            )
        }
    }

    fun onDateChanged(value: String) {
        _uiState.update { it.copy(date = maskDate(value), errorMessage = null) }
    }

    fun onTimeChanged(value: String) {
        _uiState.update { it.copy(time = maskTime(value), errorMessage = null) }
    }

    fun onDurationChanged(value: String) {
        _uiState.update { it.copy(duration = value, errorMessage = null) }
    }

    fun onPriceChanged(value: String) {
        _uiState.update { it.copy(price = maskMoney(value), errorMessage = null) }
    }

    fun onStatusChanged(value: String) {
        _uiState.update { it.copy(status = value, errorMessage = null) }
    }

    fun onPaidChanged(value: Boolean) {
        _uiState.update { it.copy(isPaid = value, errorMessage = null) }
    }

    fun onNotesChanged(value: String) {
        _uiState.update { it.copy(notes = value, errorMessage = null) }
    }

    fun editSession(session: TherapySession) {
        _uiState.update {
            it.copy(
                editingSession = session,
                selectedPatient = it.patients.firstOrNull { patient -> patient.id == session.patientId },
                date = dateFormat.format(session.date),
                time = formatTime(session.startMinute),
                duration = session.durationMinutes.toString(),
                price = formatPrice(session.priceInCents),
                status = session.status,
                isPaid = session.paymentStatus == SessionPaymentStatus.PAID,
                notes = session.notes,
                errorMessage = null
            )
        }
    }

    fun saveSession() {
        val currentState = _uiState.value
        val patientId = currentState.selectedPatient?.id ?: 0
        val psychologistId = currentState.selectedPsychologist?.id ?: 0

        viewModelScope.launch {
            when (
                val result = saveTherapySessionUseCase(
                    patientId = patientId,
                    psychologistId = psychologistId,
                    date = currentState.date,
                    time = currentState.time,
                    duration = currentState.duration,
                    price = currentState.price,
                    status = currentState.status,
                    isPaid = currentState.isPaid,
                    notes = currentState.notes,
                    currentSession = currentState.editingSession
                )
            ) {
                SaveTherapySessionResult.Success -> clearForm()

                is SaveTherapySessionResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun deleteSession(session: TherapySession) {
        viewModelScope.launch {
            deleteTherapySessionUseCase(session)
            if (_uiState.value.editingSession?.id == session.id) {
                clearForm()
            }
        }
    }

    private fun observePsychologists(workspaceId: Long?) {
        psychologistsJob?.cancel()
        patientsJob?.cancel()
        sessionsJob?.cancel()

        if (workspaceId == null || workspaceId <= 0) {
            _uiState.update {
                it.copy(
                    psychologists = emptyList(),
                    selectedPsychologist = null,
                    patients = emptyList(),
                    sessions = emptyList()
                )
            }
            return
        }

        psychologistsJob = viewModelScope.launch {
            observePsychologistsUseCase(workspaceId).collect { psychologists ->
                val selected = _uiState.value.selectedPsychologist
                val nextSelected = selected?.let { current ->
                    psychologists.firstOrNull { it.id == current.id }
                } ?: psychologists.firstOrNull()

                _uiState.update {
                    it.copy(
                        psychologists = psychologists,
                        selectedPsychologist = nextSelected
                    )
                }

                observePatients(nextSelected?.id)
                observeSessions(nextSelected?.id)
            }
        }
    }

    private fun observePatients(psychologistId: Long?) {
        patientsJob?.cancel()

        if (psychologistId == null || psychologistId <= 0) {
            _uiState.update {
                it.copy(
                    patients = emptyList(),
                    selectedPatient = null
                )
            }
            return
        }

        patientsJob = viewModelScope.launch {
            observePatientsUseCase(psychologistId).collect { patients ->
                val selected = _uiState.value.selectedPatient
                val nextSelected = selected?.let { current ->
                    patients.firstOrNull { it.id == current.id }
                } ?: patients.firstOrNull()

                _uiState.update {
                    it.copy(
                        patients = patients,
                        selectedPatient = nextSelected
                    )
                }
            }
        }
    }

    private fun observeSessions(psychologistId: Long?) {
        sessionsJob?.cancel()

        if (psychologistId == null || psychologistId <= 0) {
            _uiState.update { it.copy(sessions = emptyList()) }
            return
        }

        sessionsJob = viewModelScope.launch {
            observeTherapySessionsUseCase(psychologistId).collect { sessions ->
                _uiState.update { it.copy(sessions = sessions) }
            }
        }
    }

    private fun clearForm() {
        _uiState.update {
            it.copy(
                editingSession = null,
                date = "",
                time = "",
                duration = it.defaultDuration,
                price = it.defaultPrice,
                status = SessionStatus.SCHEDULED,
                isPaid = false,
                notes = "",
                errorMessage = null
            )
        }
    }

    private fun formatTime(startMinute: Int): String {
        val hour = startMinute / 60
        val minute = startMinute % 60
        return "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
    }

    private fun formatPrice(priceInCents: Long): String {
        val value = priceInCents / 100.0
        return "%.2f".format(Locale("pt", "BR"), value)
    }

    private fun formatPriceInput(priceInCents: Long): String {
        if (priceInCents <= 0) return ""
        return formatPrice(priceInCents).removePrefix("R$ ")
    }

    private companion object {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    }
}
