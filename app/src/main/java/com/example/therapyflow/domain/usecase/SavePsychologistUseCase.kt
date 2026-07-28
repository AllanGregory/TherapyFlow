package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.repository.PsychologistRepository
import com.example.therapyflow.domain.util.normalizeBrazilianPhone

class SavePsychologistUseCase(
    private val psychologistRepository: PsychologistRepository
) {
    suspend operator fun invoke(
        workspaceId: Long,
        name: String,
        email: String,
        phone: String,
        document: String,
        currentPsychologist: Psychologist?
    ): SavePsychologistResult {
        val normalizedName = name.trim()

        if (workspaceId <= 0) {
            return SavePsychologistResult.Error("Salve um workspace antes de adicionar psicologo.")
        }

        if (normalizedName.isBlank()) {
            return SavePsychologistResult.Error("Informe o nome do psicologo.")
        }

        val psychologist = Psychologist(
            id = currentPsychologist?.id ?: 0,
            workspaceId = workspaceId,
            name = normalizedName,
            email = email.trim(),
            phone = normalizeBrazilianPhone(phone),
            document = document.trim()
        )

        psychologistRepository.save(psychologist)
        return SavePsychologistResult.Success
    }
}

sealed interface SavePsychologistResult {
    data object Success : SavePsychologistResult
    data class Error(val message: String) : SavePsychologistResult
}
