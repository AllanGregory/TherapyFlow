package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.repository.PsychologistRepository
import kotlinx.coroutines.flow.Flow

class ObservePsychologistsUseCase(
    private val psychologistRepository: PsychologistRepository
) {
    operator fun invoke(workspaceId: Long): Flow<List<Psychologist>> {
        return psychologistRepository.observeByWorkspace(workspaceId)
    }
}
