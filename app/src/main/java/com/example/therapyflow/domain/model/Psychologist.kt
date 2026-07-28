package com.example.therapyflow.domain.model

data class Psychologist(
    val id: Long,
    val workspaceId: Long,
    val name: String,
    val email: String,
    val phone: String,
    val document: String
)
