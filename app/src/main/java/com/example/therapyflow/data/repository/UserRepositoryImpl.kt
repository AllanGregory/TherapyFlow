package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.UserDao
import com.example.therapyflow.data.entity.UserEntity
import com.example.therapyflow.data.security.PasswordHasher
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepositoryImpl(
    private val userDao: UserDao
) : UserRepository {
    override fun observeByWorkspace(workspaceId: Long): Flow<List<User>> {
        return userDao.observeByWorkspace(workspaceId).map { users ->
            users.map { it.toDomain() }
        }
    }

    override suspend fun findById(id: Long): User? {
        return userDao.findById(id)?.toDomain()
    }

    override suspend fun findByEmail(email: String): User? {
        return userDao.findByEmail(email)?.toDomain()
    }

    override suspend fun save(user: User, password: String): Long {
        return userDao.insert(user.toEntity(PasswordHasher.hash(password)))
    }

    override suspend fun changePassword(userId: Long, newPassword: String): Boolean {
        val user = userDao.findById(userId) ?: return false
        userDao.updatePassword(
            id = user.id,
            password = PasswordHasher.hash(newPassword)
        )
        return true
    }

    override suspend fun delete(user: User, password: String) {
        userDao.delete(user.toEntity(password))
    }

    private fun User.toEntity(password: String): UserEntity {
        return UserEntity(
            id = id,
            workspaceId = workspaceId,
            name = name,
            email = email,
            password = password,
            role = role
        )
    }
}
