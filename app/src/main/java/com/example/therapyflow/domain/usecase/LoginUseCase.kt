package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.repository.AuthLoginResult
import com.example.therapyflow.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): LoginResult {
        val normalizedEmail = email.trim()

        if (normalizedEmail.isBlank()) {
            return LoginResult.Error("Informe o e-mail.")
        }

        if (password.isBlank()) {
            return LoginResult.Error("Informe a senha.")
        }

        return when (val result = authRepository.login(
            email = normalizedEmail,
            password = password
        )) {
            is AuthLoginResult.Success -> LoginResult.Success(result.user)
            AuthLoginResult.PendingActivation -> LoginResult.Error("Conta pendente de ativação.")
            AuthLoginResult.InvalidCredentials -> LoginResult.Error("E-mail ou senha inválidos.")
        }
    }
}

sealed interface LoginResult {
    data class Success(val user: User) : LoginResult
    data class Error(val message: String) : LoginResult
}
