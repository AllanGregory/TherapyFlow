package com.example.therapyflow.domain.model

data class WorkspaceWithPsychologists(
    val workspace: Workspace,
    val psychologists: List<Psychologist>
)
