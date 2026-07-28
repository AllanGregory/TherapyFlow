package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.model.UserRole
import com.example.therapyflow.domain.repository.UserRepository

class ChangePatientPasswordUseCase(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        user: User,
        newPassword: String,
        passwordConfirmation: String
    ): ChangePatientPasswordResult {
        if (user.role != UserRole.PATIENT) {
            return ChangePatientPasswordResult.Error("Apenas pacientes podem alterar a senha por aqui.")
        }

        if (newPassword.isBlank()) {
            return ChangePatientPasswordResult.Error("Informe a nova senha.")
        }

        if (newPassword.length < MIN_PASSWORD_LENGTH) {
            return ChangePatientPasswordResult.Error("A senha deve ter pelo menos 6 caracteres.")
        }

        if (newPassword != passwordConfirmation) {
            return ChangePatientPasswordResult.Error("A confirmação de senha não confere.")
        }

        return if (userRepository.changePassword(user.id, newPassword)) {
            ChangePatientPasswordResult.Success
        } else {
            ChangePatientPasswordResult.Error("Não foi possível alterar a senha.")
        }
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}

sealed interface ChangePatientPasswordResult {
    data object Success : ChangePatientPasswordResult
    data class Error(val message: String) : ChangePatientPasswordResult
}
