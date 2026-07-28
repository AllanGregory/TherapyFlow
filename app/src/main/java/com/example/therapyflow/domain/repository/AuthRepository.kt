package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): AuthLoginResult
    suspend fun ensureDefaultUsers()
}

sealed interface AuthLoginResult {
    data class Success(val user: User) : AuthLoginResult
    data object PendingActivation : AuthLoginResult
    data object InvalidCredentials : AuthLoginResult
}
