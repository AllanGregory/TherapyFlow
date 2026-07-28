package com.example.therapyflow.presentation.workspace

import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.Workspace

data class WorkspaceUiState(
    val workspaces: List<Workspace> = emptyList(),
    val psychologists: List<Psychologist> = emptyList(),
    val selectedWorkspace: Workspace? = null,
    val editingPsychologist: Psychologist? = null,
    val workspaceName: String = "",
    val psychologistName: String = "",
    val psychologistEmail: String = "",
    val psychologistPhone: String = "",
    val psychologistDocument: String = "",
    val errorMessage: String? = null
)
