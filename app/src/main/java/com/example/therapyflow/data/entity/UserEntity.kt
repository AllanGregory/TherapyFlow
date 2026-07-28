package com.example.therapyflow.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.therapyflow.domain.model.User

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["workspaceId"]),
        Index(value = ["email"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val workspaceId: Long,
    val name: String,
    val email: String,
    val password: String,
    val role: String
) {
    fun toDomain(): User {
        return User(
            id = id,
            workspaceId = workspaceId,
            name = name,
            email = email,
            role = role
        )
    }
}
