package com.example.therapyflow.data.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.therapyflow.data.entity.PsychologistEntity
import com.example.therapyflow.data.entity.WorkspaceEntity
import com.example.therapyflow.domain.model.WorkspaceWithPsychologists

data class WorkspaceWithPsychologistsEntity(
    @Embedded val workspace: WorkspaceEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "workspaceId"
    )
    val psychologists: List<PsychologistEntity>
) {
    fun toDomain(): WorkspaceWithPsychologists {
        return WorkspaceWithPsychologists(
            workspace = workspace.toDomain(),
            psychologists = psychologists.map { it.toDomain() }
        )
    }
}
