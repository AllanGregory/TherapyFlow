package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.model.WorkspaceWithPsychologists
import kotlinx.coroutines.flow.Flow

interface WorkspaceRepository {
    fun observeAll(): Flow<List<Workspace>>
    fun observeWithPsychologists(id: Long): Flow<WorkspaceWithPsychologists?>
    suspend fun findById(id: Long): Workspace?
    suspend fun save(workspace: Workspace): Long
    suspend fun delete(workspace: Workspace)
}
