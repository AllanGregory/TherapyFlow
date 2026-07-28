package com.example.therapyflow.domain.model

data class Patient(
    val id: Long,
    val workspaceId: Long,
    val psychologistId: Long,
    val name: String,
    val phone: String,
    val email: String,
    val cpf: String,
    val birthDate: Long?,
    val address: String,
    val notes: String
)
