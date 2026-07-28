package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.WorkspaceDao
import com.example.therapyflow.data.entity.WorkspaceEntity
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.model.WorkspaceWithPsychologists
import com.example.therapyflow.domain.repository.WorkspaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkspaceRepositoryImpl(
    private val workspaceDao: WorkspaceDao
) : WorkspaceRepository {
    override fun observeAll(): Flow<List<Workspace>> {
        return workspaceDao.observeAll().map { workspaces ->
            workspaces.map { it.toDomain() }
        }
    }

    override fun observeWithPsychologists(id: Long): Flow<WorkspaceWithPsychologists?> {
        return workspaceDao.observeWithPsychologists(id).map { it?.toDomain() }
    }

    override suspend fun findById(id: Long): Workspace? {
        return workspaceDao.findById(id)?.toDomain()
    }

    override suspend fun save(workspace: Workspace): Long {
        return workspaceDao.insert(workspace.toEntity())
    }

    override suspend fun delete(workspace: Workspace) {
        workspaceDao.delete(workspace.toEntity())
    }

    private fun Workspace.toEntity(): WorkspaceEntity {
        return WorkspaceEntity(
            id = id,
            name = name,
            createdAt = createdAt
        )
    }
}
