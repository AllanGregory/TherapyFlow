package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.UserDao
import com.example.therapyflow.data.entity.UserEntity
import com.example.therapyflow.domain.model.User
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

    override suspend fun ensureDefaultUser() {
        if (userDao.countUsers() > 0) return

        userDao.insert(
            UserEntity(
                workspaceId = DEFAULT_WORKSPACE_ID,
                name = "Administrador",
                email = DEFAULT_EMAIL,
                password = DEFAULT_PASSWORD,
                role = "Administrador"
            )
        )
    }

    private companion object {
        const val DEFAULT_WORKSPACE_ID = 1L
        const val DEFAULT_EMAIL = "admin@therapyflow.com"
        const val DEFAULT_PASSWORD = "123456"
    }
}
