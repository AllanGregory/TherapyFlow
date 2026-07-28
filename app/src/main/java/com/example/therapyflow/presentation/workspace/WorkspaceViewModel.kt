package com.example.therapyflow.presentation.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.usecase.DeletePsychologistUseCase
import com.example.therapyflow.domain.usecase.DeleteWorkspaceUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistsUseCase
import com.example.therapyflow.domain.usecase.ObserveWorkspacesUseCase
import com.example.therapyflow.domain.usecase.SavePsychologistResult
import com.example.therapyflow.domain.usecase.SavePsychologistUseCase
import com.example.therapyflow.domain.usecase.SaveWorkspaceResult
import com.example.therapyflow.domain.usecase.SaveWorkspaceUseCase
import com.example.therapyflow.domain.util.normalizeBrazilianPhone
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WorkspaceViewModel(
    private val observeWorkspacesUseCase: ObserveWorkspacesUseCase,
    private val saveWorkspaceUseCase: SaveWorkspaceUseCase,
    private val deleteWorkspaceUseCase: DeleteWorkspaceUseCase,
    private val observePsychologistsUseCase: ObservePsychologistsUseCase,
    private val savePsychologistUseCase: SavePsychologistUseCase,
    private val deletePsychologistUseCase: DeletePsychologistUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(WorkspaceUiState())
    val uiState: StateFlow<WorkspaceUiState> = _uiState.asStateFlow()

    private var psychologistsJob: Job? = null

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
                        selectedWorkspace = nextSelected,
                        workspaceName = nextSelected?.name.orEmpty()
                    )
                }

                observePsychologists(nextSelected?.id)
            }
        }
    }

    fun onWorkspaceNameChanged(name: String) {
        _uiState.update {
            it.copy(
                workspaceName = name,
                errorMessage = null
            )
        }
    }

    fun newWorkspace() {
        _uiState.update {
            it.copy(
                selectedWorkspace = null,
                workspaceName = "",
                psychologists = emptyList(),
                editingPsychologist = null,
                psychologistName = "",
                psychologistEmail = "",
                psychologistPhone = "",
                psychologistDocument = "",
                errorMessage = null
            )
        }
        observePsychologists(null)
    }

    fun onPsychologistNameChanged(name: String) {
        _uiState.update { it.copy(psychologistName = name, errorMessage = null) }
    }

    fun onPsychologistEmailChanged(email: String) {
        _uiState.update { it.copy(psychologistEmail = email, errorMessage = null) }
    }

    fun onPsychologistPhoneChanged(phone: String) {
        _uiState.update { it.copy(psychologistPhone = normalizeBrazilianPhone(phone), errorMessage = null) }
    }

    fun onPsychologistDocumentChanged(document: String) {
        _uiState.update { it.copy(psychologistDocument = document, errorMessage = null) }
    }

    fun selectWorkspace(workspace: Workspace) {
        _uiState.update {
            it.copy(
                selectedWorkspace = workspace,
                workspaceName = workspace.name,
                editingPsychologist = null,
                psychologistName = "",
                psychologistEmail = "",
                psychologistPhone = "",
                psychologistDocument = "",
                errorMessage = null
            )
        }
        observePsychologists(workspace.id)
    }

    fun saveWorkspace() {
        val currentState = _uiState.value
        viewModelScope.launch {
            when (
                val result = saveWorkspaceUseCase(
                    name = currentState.workspaceName,
                    currentWorkspace = currentState.selectedWorkspace
                )
            ) {
                SaveWorkspaceResult.Success -> {
                    _uiState.update { it.copy(errorMessage = null) }
                }

                is SaveWorkspaceResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun deleteSelectedWorkspace() {
        val workspace = _uiState.value.selectedWorkspace ?: return

        viewModelScope.launch {
            deleteWorkspaceUseCase(workspace)
            _uiState.update {
                it.copy(
                    selectedWorkspace = null,
                    workspaceName = "",
                    psychologists = emptyList(),
                    errorMessage = null
                )
            }
        }
    }

    fun editPsychologist(psychologist: Psychologist) {
        _uiState.update {
            it.copy(
                editingPsychologist = psychologist,
                psychologistName = psychologist.name,
                psychologistEmail = psychologist.email,
                psychologistPhone = normalizeBrazilianPhone(psychologist.phone),
                psychologistDocument = psychologist.document,
                errorMessage = null
            )
        }
    }

    fun savePsychologist() {
        val currentState = _uiState.value
        val workspaceId = currentState.selectedWorkspace?.id ?: 0

        viewModelScope.launch {
            when (
                val result = savePsychologistUseCase(
                    workspaceId = workspaceId,
                    name = currentState.psychologistName,
                    email = currentState.psychologistEmail,
                    phone = currentState.psychologistPhone,
                    document = currentState.psychologistDocument,
                    currentPsychologist = currentState.editingPsychologist
                )
            ) {
                SavePsychologistResult.Success -> {
                    _uiState.update {
                        it.copy(
                            editingPsychologist = null,
                            psychologistName = "",
                            psychologistEmail = "",
                            psychologistPhone = "",
                            psychologistDocument = "",
                            errorMessage = null
                        )
                    }
                }

                is SavePsychologistResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun deletePsychologist(psychologist: Psychologist) {
        viewModelScope.launch {
            deletePsychologistUseCase(psychologist)
        }
    }

    private fun observePsychologists(workspaceId: Long?) {
        psychologistsJob?.cancel()

        if (workspaceId == null || workspaceId <= 0) {
            _uiState.update { it.copy(psychologists = emptyList()) }
            return
        }

        psychologistsJob = viewModelScope.launch {
            observePsychologistsUseCase(workspaceId).collect { psychologists ->
                _uiState.update { it.copy(psychologists = psychologists) }
            }
        }
    }
}
