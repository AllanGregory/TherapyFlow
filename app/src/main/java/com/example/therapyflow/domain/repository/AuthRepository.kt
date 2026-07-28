package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): User?
    suspend fun ensureDefaultUsers()
}
