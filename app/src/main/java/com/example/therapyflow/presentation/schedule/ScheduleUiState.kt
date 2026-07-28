package com.example.therapyflow.presentation.schedule

import com.example.therapyflow.domain.model.AgendaSlot
import com.example.therapyflow.domain.model.Availability
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.ScheduleBlock
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.Workspace

data class ScheduleUiState(
    val workspaces: List<Workspace> = emptyList(),
    val psychologists: List<Psychologist> = emptyList(),
    val availabilities: List<Availability> = emptyList(),
    val blocks: List<ScheduleBlock> = emptyList(),
    val sessions: List<TherapySession> = emptyList(),
    val slots: List<AgendaSlot> = emptyList(),
    val selectedWorkspace: Workspace? = null,
    val selectedPsychologist: Psychologist? = null,
    val date: String = "",
    val selectedAvailabilityWeekdays: Set<Int> = setOf(1),
    val availabilityStart: String = "08:00",
    val availabilityEnd: String = "18:00",
    val availabilityDuration: String = "50",
    val blockStart: String = "",
    val blockEnd: String = "",
    val blockReason: String = "",
    val errorMessage: String? = null
)
