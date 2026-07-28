package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.UserDao
import com.example.therapyflow.data.entity.UserEntity
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.model.UserRole
import com.example.therapyflow.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val userDao: UserDao
) : AuthRepository {
    override suspend fun login(email: String, password: String): User? {
        return userDao.findByCredentials(
            email = email,
            password = password
        )?.toDomain()
    }

    override suspend fun ensureDefaultUsers() {
        defaultUsers.forEach { user ->
            if (userDao.findByEmail(user.email) == null) {
                userDao.insert(user)
            }
        }
    }

    private companion object {
        const val DEFAULT_WORKSPACE_ID = 1L
        const val DEFAULT_PASSWORD = "123456"

        val defaultUsers = listOf(
            UserEntity(
                workspaceId = DEFAULT_WORKSPACE_ID,
                name = "Administrador",
                email = "admin@therapyflow.com",
                password = DEFAULT_PASSWORD,
                role = UserRole.ADMIN
            ),
            UserEntity(
                workspaceId = DEFAULT_WORKSPACE_ID,
                name = "Paciente",
                email = "paciente@therapyflow.com",
                password = DEFAULT_PASSWORD,
                role = UserRole.PATIENT
            ),
            UserEntity(
                workspaceId = DEFAULT_WORKSPACE_ID,
                name = "Psicologo",
                email = "psicologo@therapyflow.com",
                password = DEFAULT_PASSWORD,
                role = UserRole.PSYCHOLOGIST
            )
        )
    }
}
