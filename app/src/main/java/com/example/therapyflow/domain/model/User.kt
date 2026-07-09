package com.example.therapyflow.domain.model

data class User(
    val id: Long,
    val workspaceId: Long,
    val name: String,
    val email: String,
    val role: String
)
