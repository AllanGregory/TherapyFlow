package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.Psychologist
import kotlinx.coroutines.flow.Flow

interface PsychologistRepository {
    fun observeByWorkspace(workspaceId: Long): Flow<List<Psychologist>>
    suspend fun findById(id: Long): Psychologist?
    suspend fun save(psychologist: Psychologist): Long
    suspend fun delete(psychologist: Psychologist)
}
