package com.example.therapyflow.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.therapyflow.domain.model.Psychologist

@Entity(
    tableName = "psychologists",
    foreignKeys = [
        ForeignKey(
            entity = WorkspaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["workspaceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["workspaceId"]),
        Index(value = ["email"])
    ]
)
data class PsychologistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val workspaceId: Long,
    val name: String,
    val email: String,
    val phone: String,
    val document: String
) {
    fun toDomain(): Psychologist {
        return Psychologist(
            id = id,
            workspaceId = workspaceId,
            name = name,
            email = email,
            phone = phone,
            document = document
        )
    }
}
