package com.example.therapyflow.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.therapyflow.domain.model.Workspace

@Entity(tableName = "workspaces")
data class WorkspaceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val createdAt: Long
) {
    fun toDomain(): Workspace {
        return Workspace(
            id = id,
            name = name,
            createdAt = createdAt
        )
    }
}
