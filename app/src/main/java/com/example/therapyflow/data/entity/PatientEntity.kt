package com.example.therapyflow.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.PatientActivationStatus

@Entity(
    tableName = "patients",
    foreignKeys = [
        ForeignKey(
            entity = WorkspaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["workspaceId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PsychologistEntity::class,
            parentColumns = ["id"],
            childColumns = ["psychologistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["workspaceId"]),
        Index(value = ["psychologistId"]),
        Index(value = ["activationCode"], unique = true)
    ]
)
data class PatientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val workspaceId: Long,
    val psychologistId: Long,
    val name: String,
    val phone: String,
    val email: String,
    val cpf: String,
    val birthDate: Long?,
    val address: String,
    val notes: String,
    val activationStatus: String = PatientActivationStatus.ACTIVE,
    val activationCode: String? = null,
    val activationCodeCreatedAt: Long? = null,
    val activatedAt: Long? = null
) {
    fun toDomain(): Patient {
        return Patient(
            id = id,
            workspaceId = workspaceId,
            psychologistId = psychologistId,
            name = name,
            phone = phone,
            email = email,
            cpf = cpf,
            birthDate = birthDate,
            address = address,
            notes = notes,
            activationStatus = activationStatus,
            activationCode = activationCode,
            activationCodeCreatedAt = activationCodeCreatedAt,
            activatedAt = activatedAt
        )
    }
}
