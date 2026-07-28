package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.PsychologistDao
import com.example.therapyflow.data.entity.PsychologistEntity
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.repository.PsychologistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PsychologistRepositoryImpl(
    private val psychologistDao: PsychologistDao
) : PsychologistRepository {
    override fun observeByWorkspace(workspaceId: Long): Flow<List<Psychologist>> {
        return psychologistDao.observeByWorkspace(workspaceId).map { psychologists ->
            psychologists.map { it.toDomain() }
        }
    }

    override suspend fun findById(id: Long): Psychologist? {
        return psychologistDao.findById(id)?.toDomain()
    }

    override suspend fun save(psychologist: Psychologist): Long {
        return psychologistDao.insert(psychologist.toEntity())
    }

    override suspend fun delete(psychologist: Psychologist) {
        psychologistDao.delete(psychologist.toEntity())
    }

    private fun Psychologist.toEntity(): PsychologistEntity {
        return PsychologistEntity(
            id = id,
            workspaceId = workspaceId,
            name = name,
            email = email,
            phone = phone,
            document = document
        )
    }
}
