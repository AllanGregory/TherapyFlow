package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.repository.AuthRepository

class SeedLoginUsersUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.ensureDefaultUsers()
    }
}
