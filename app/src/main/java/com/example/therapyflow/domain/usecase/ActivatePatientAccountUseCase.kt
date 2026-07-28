package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.PatientActivationStatus
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.model.UserRole
import com.example.therapyflow.domain.repository.PatientRepository
import com.example.therapyflow.domain.repository.UserRepository

class ActivatePatientAccountUseCase(
    private val patientRepository: PatientRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        email: String,
        activationCode: String,
        password: String,
        passwordConfirmation: String
    ): ActivatePatientAccountResult {
        val normalizedEmail = email.trim()
        val normalizedCode = activationCode.trim()

        if (normalizedEmail.isBlank()) {
            return ActivatePatientAccountResult.Error("Informe o e-mail cadastrado.")
        }

        if (normalizedCode.isBlank()) {
            return ActivatePatientAccountResult.Error("Informe o código de ativação.")
        }

        val passwordValidation = validatePassword(password, passwordConfirmation)
        if (passwordValidation != null) return ActivatePatientAccountResult.Error(passwordValidation)

        val patientByEmail = patientRepository.findByEmail(normalizedEmail)
            ?: return ActivatePatientAccountResult.Error("Paciente não encontrado.")

        if (patientByEmail.activationStatus == PatientActivationStatus.ACTIVE) {
            return ActivatePatientAccountResult.Error("Esta conta já está ativa.")
        }

        val patient = patientRepository.findByEmailAndActivationCode(
            email = normalizedEmail,
            activationCode = normalizedCode
        ) ?: return ActivatePatientAccountResult.Error("Código de ativação inválido.")

        if (patient.activationStatus != PatientActivationStatus.PENDING) {
            return ActivatePatientAccountResult.Error("Esta conta já está ativa.")
        }

        val existingUser = userRepository.findByEmail(normalizedEmail)
        if (existingUser != null && existingUser.role != UserRole.PATIENT) {
            return ActivatePatientAccountResult.Error("Este e-mail já está vinculado a outro perfil.")
        }

        val activatedUser = User(
            id = existingUser?.id ?: 0,
            workspaceId = patient.workspaceId,
            name = patient.name,
            email = normalizedEmail,
            role = UserRole.PATIENT
        )

        userRepository.save(
            user = activatedUser,
            password = password
        )

        patientRepository.save(
            patient.copy(
                activationStatus = PatientActivationStatus.ACTIVE,
                activationCode = null,
                activatedAt = System.currentTimeMillis()
            )
        )

        return ActivatePatientAccountResult.Success
    }

    private fun validatePassword(password: String, passwordConfirmation: String): String? {
        if (password.isBlank()) return "Informe a nova senha."
        if (password.length < MIN_PASSWORD_LENGTH) return "A senha deve ter pelo menos 6 caracteres."
        if (password != passwordConfirmation) return "A confirmação de senha não confere."
        return null
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}

sealed interface ActivatePatientAccountResult {
    data object Success : ActivatePatientAccountResult
    data class Error(val message: String) : ActivatePatientAccountResult
}
