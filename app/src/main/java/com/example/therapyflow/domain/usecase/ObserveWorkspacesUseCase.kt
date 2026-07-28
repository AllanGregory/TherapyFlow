package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.repository.WorkspaceRepository
import kotlinx.coroutines.flow.Flow

class ObserveWorkspacesUseCase(
    private val workspaceRepository: WorkspaceRepository
) {
    operator fun invoke(): Flow<List<Workspace>> {
        return workspaceRepository.observeAll()
    }
}
