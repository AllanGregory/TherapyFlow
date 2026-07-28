package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.UserDao
import com.example.therapyflow.data.dao.PatientDao
import com.example.therapyflow.data.entity.UserEntity
import com.example.therapyflow.data.security.PasswordHasher
import com.example.therapyflow.domain.model.PatientActivationStatus
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.model.UserRole
import com.example.therapyflow.domain.repository.AuthLoginResult
import com.example.therapyflow.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val userDao: UserDao,
    private val patientDao: PatientDao
) : AuthRepository {
    override suspend fun login(email: String, password: String): AuthLoginResult {
        val patient = patientDao.findByEmail(email)
        if (patient?.activationStatus == PatientActivationStatus.PENDING) {
            return AuthLoginResult.PendingActivation
        }

        val user = userDao.findByEmail(email) ?: return AuthLoginResult.InvalidCredentials
        if (!PasswordHasher.verify(password = password, storedPassword = user.password)) {
            return AuthLoginResult.InvalidCredentials
        }

        if (PasswordHasher.needsUpgrade(user.password)) {
            userDao.updatePassword(user.id, PasswordHasher.hash(password))
        }

        return AuthLoginResult.Success(user.toDomain())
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
                password = PasswordHasher.hash(DEFAULT_PASSWORD),
                role = UserRole.ADMIN
            ),
            UserEntity(
                workspaceId = DEFAULT_WORKSPACE_ID,
                name = "Paciente",
                email = "paciente@therapyflow.com",
                password = PasswordHasher.hash(DEFAULT_PASSWORD),
                role = UserRole.PATIENT
            ),
            UserEntity(
                workspaceId = DEFAULT_WORKSPACE_ID,
                name = "Psicologo",
                email = "psicologo@therapyflow.com",
                password = PasswordHasher.hash(DEFAULT_PASSWORD),
                role = UserRole.PSYCHOLOGIST
            )
        )
    }
}
