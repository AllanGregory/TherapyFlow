package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.repository.WorkspaceRepository

class SaveWorkspaceUseCase(
    private val workspaceRepository: WorkspaceRepository
) {
    suspend operator fun invoke(name: String, currentWorkspace: Workspace?): SaveWorkspaceResult {
        val normalizedName = name.trim()

        if (normalizedName.isBlank()) {
            return SaveWorkspaceResult.Error("Informe o nome da clinica ou profissional.")
        }

        val workspace = Workspace(
            id = currentWorkspace?.id ?: 0,
            name = normalizedName,
            createdAt = currentWorkspace?.createdAt ?: System.currentTimeMillis()
        )

        workspaceRepository.save(workspace)
        return SaveWorkspaceResult.Success
    }
}

sealed interface SaveWorkspaceResult {
    data object Success : SaveWorkspaceResult
    data class Error(val message: String) : SaveWorkspaceResult
}
