package com.example.therapyflow.presentation.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.usecase.DeletePatientUseCase
import com.example.therapyflow.domain.usecase.ObservePatientsUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistsUseCase
import com.example.therapyflow.domain.usecase.ObserveWorkspacesUseCase
import com.example.therapyflow.domain.usecase.RegeneratePatientActivationCodeResult
import com.example.therapyflow.domain.usecase.RegeneratePatientActivationCodeUseCase
import com.example.therapyflow.domain.usecase.SavePatientResult
import com.example.therapyflow.domain.usecase.SavePatientUseCase
import com.example.therapyflow.domain.util.normalizeBrazilianPhone
import com.example.therapyflow.ui.components.maskDate
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PatientsViewModel(
    private val observeWorkspacesUseCase: ObserveWorkspacesUseCase,
    private val observePsychologistsUseCase: ObservePsychologistsUseCase,
    private val observePatientsUseCase: ObservePatientsUseCase,
    private val savePatientUseCase: SavePatientUseCase,
    private val deletePatientUseCase: DeletePatientUseCase,
    private val regeneratePatientActivationCodeUseCase: RegeneratePatientActivationCodeUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(PatientsUiState())
    val uiState: StateFlow<PatientsUiState> = _uiState.asStateFlow()

    private var psychologistsJob: Job? = null
    private var patientsJob: Job? = null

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
    }

    fun selectWorkspace(workspace: Workspace) {
        _uiState.update {
            it.copy(
                selectedWorkspace = workspace,
                selectedPsychologist = null,
                psychologists = emptyList(),
                patients = emptyList(),
                editingPatient = null,
                patientPendingActivationCodeRegeneration = null,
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
                patients = emptyList(),
                editingPatient = null,
                patientPendingActivationCodeRegeneration = null,
                errorMessage = null
            )
        }
        clearForm()
        observePatients(psychologist.id)
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onPhoneChanged(value: String) {
        _uiState.update { it.copy(phone = normalizeBrazilianPhone(value), errorMessage = null) }
    }

    fun onCpfChanged(value: String) {
        _uiState.update { it.copy(cpf = value, errorMessage = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onAddressChanged(value: String) {
        _uiState.update { it.copy(address = value, errorMessage = null) }
    }

    fun onBirthDateChanged(value: String) {
        _uiState.update { it.copy(birthDate = maskDate(value), errorMessage = null) }
    }

    fun onNotesChanged(value: String) {
        _uiState.update { it.copy(notes = value, errorMessage = null) }
    }

    fun editPatient(patient: Patient) {
        _uiState.update {
            it.copy(
                editingPatient = patient,
                name = patient.name,
                phone = normalizeBrazilianPhone(patient.phone),
                cpf = patient.cpf,
                email = patient.email,
                address = patient.address,
                birthDate = patient.birthDate?.let(dateFormat::format).orEmpty(),
                notes = patient.notes,
                errorMessage = null
            )
        }
    }

    fun savePatient() {
        val currentState = _uiState.value
        val workspaceId = currentState.selectedWorkspace?.id ?: 0
        val psychologistId = currentState.selectedPsychologist?.id ?: 0

        viewModelScope.launch {
            when (
                val result = savePatientUseCase(
                    workspaceId = workspaceId,
                    psychologistId = psychologistId,
                    name = currentState.name,
                    phone = currentState.phone,
                    cpf = currentState.cpf,
                    email = currentState.email,
                    address = currentState.address,
                    birthDate = currentState.birthDate,
                    notes = currentState.notes,
                    currentPatient = currentState.editingPatient
                )
            ) {
                SavePatientResult.Success -> clearForm()

                is SavePatientResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun deletePatient(patient: Patient) {
        viewModelScope.launch {
            deletePatientUseCase(patient)
            if (_uiState.value.editingPatient?.id == patient.id) {
                clearForm()
            }
        }
    }

    fun requestActivationCodeRegeneration(patient: Patient) {
        _uiState.update {
            it.copy(
                patientPendingActivationCodeRegeneration = patient,
                generatedActivationCode = null,
                successMessage = null,
                errorMessage = null
            )
        }
    }

    fun cancelActivationCodeRegeneration() {
        _uiState.update {
            it.copy(
                patientPendingActivationCodeRegeneration = null,
                errorMessage = null
            )
        }
    }

    fun confirmActivationCodeRegeneration() {
        val state = _uiState.value
        val patient = state.patientPendingActivationCodeRegeneration ?: return
        val selectedPsychologistId = state.selectedPsychologist?.id

        viewModelScope.launch {
            when (
                val result = regeneratePatientActivationCodeUseCase(
                    patientId = patient.id,
                    accessiblePsychologistId = selectedPsychologistId
                )
            ) {
                is RegeneratePatientActivationCodeResult.Success -> {
                    _uiState.update {
                        it.copy(
                            patientPendingActivationCodeRegeneration = null,
                            generatedActivationCode = result.activationCode,
                            successMessage = "Novo código de ativação gerado.",
                            errorMessage = null
                        )
                    }
                }

                is RegeneratePatientActivationCodeResult.Error -> {
                    _uiState.update {
                        it.copy(
                            patientPendingActivationCodeRegeneration = null,
                            generatedActivationCode = null,
                            successMessage = null,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    private fun observePsychologists(workspaceId: Long?) {
        psychologistsJob?.cancel()
        patientsJob?.cancel()

        if (workspaceId == null || workspaceId <= 0) {
            _uiState.update {
                it.copy(
                    psychologists = emptyList(),
                    selectedPsychologist = null,
                    patients = emptyList()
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
            }
        }
    }

    private fun observePatients(psychologistId: Long?) {
        patientsJob?.cancel()

        if (psychologistId == null || psychologistId <= 0) {
            _uiState.update { it.copy(patients = emptyList()) }
            return
        }

        patientsJob = viewModelScope.launch {
            observePatientsUseCase(psychologistId).collect { patients ->
                _uiState.update { it.copy(patients = patients) }
            }
        }
    }

    private fun clearForm() {
        _uiState.update {
            it.copy(
                editingPatient = null,
                name = "",
                phone = "",
                cpf = "",
                email = "",
                address = "",
                birthDate = "",
                notes = "",
                generatedActivationCode = null,
                successMessage = null,
                errorMessage = null
            )
        }
    }

    private companion object {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    }
}
