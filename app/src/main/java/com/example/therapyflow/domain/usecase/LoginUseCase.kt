package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.User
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

        val user = authRepository.login(
            email = normalizedEmail,
            password = password
        )

        return if (user != null) {
            LoginResult.Success(user)
        } else {
            LoginResult.Error("E-mail ou senha invalidos.")
        }
    }
}

sealed interface LoginResult {
    data class Success(val user: User) : LoginResult
    data class Error(val message: String) : LoginResult
}
