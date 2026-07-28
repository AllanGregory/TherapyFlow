package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeByWorkspace(workspaceId: Long): Flow<List<User>>
    suspend fun findById(id: Long): User?
    suspend fun findByEmail(email: String): User?
    suspend fun save(user: User, password: String): Long
    suspend fun changePassword(userId: Long, newPassword: String): Boolean
    suspend fun delete(user: User, password: String)
}
