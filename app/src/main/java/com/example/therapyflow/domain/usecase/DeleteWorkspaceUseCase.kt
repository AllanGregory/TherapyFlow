package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.repository.WorkspaceRepository

class DeleteWorkspaceUseCase(
    private val workspaceRepository: WorkspaceRepository
) {
    suspend operator fun invoke(workspace: Workspace) {
        workspaceRepository.delete(workspace)
    }
}
