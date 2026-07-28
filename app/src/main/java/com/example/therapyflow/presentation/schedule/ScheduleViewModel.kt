package com.example.therapyflow.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.Availability
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.ScheduleBlock
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.usecase.DeleteAvailabilityUseCase
import com.example.therapyflow.domain.usecase.DeleteScheduleBlockUseCase
import com.example.therapyflow.domain.usecase.GenerateAgendaSlotsUseCase
import com.example.therapyflow.domain.usecase.ObserveAvailabilitiesUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistsUseCase
import com.example.therapyflow.domain.usecase.ObserveScheduleBlocksUseCase
import com.example.therapyflow.domain.usecase.ObserveTherapySessionsUseCase
import com.example.therapyflow.domain.usecase.ObserveWorkspacesUseCase
import com.example.therapyflow.domain.usecase.SaveAvailabilityResult
import com.example.therapyflow.domain.usecase.SaveAvailabilityUseCase
import com.example.therapyflow.domain.usecase.SaveScheduleBlockResult
import com.example.therapyflow.domain.usecase.SaveScheduleBlockUseCase
import com.example.therapyflow.ui.components.maskDate
import com.example.therapyflow.ui.components.maskTime
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScheduleViewModel(
    private val observeWorkspacesUseCase: ObserveWorkspacesUseCase,
    private val observePsychologistsUseCase: ObservePsychologistsUseCase,
    private val observeAvailabilitiesUseCase: ObserveAvailabilitiesUseCase,
    private val saveAvailabilityUseCase: SaveAvailabilityUseCase,
    private val deleteAvailabilityUseCase: DeleteAvailabilityUseCase,
    private val observeScheduleBlocksUseCase: ObserveScheduleBlocksUseCase,
    private val saveScheduleBlockUseCase: SaveScheduleBlockUseCase,
    private val deleteScheduleBlockUseCase: DeleteScheduleBlockUseCase,
    private val observeTherapySessionsUseCase: ObserveTherapySessionsUseCase,
    private val generateAgendaSlotsUseCase: GenerateAgendaSlotsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScheduleUiState(date = dateFormat.format(System.currentTimeMillis())))
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private var psychologistsJob: Job? = null
    private var availabilitiesJob: Job? = null
    private var blocksJob: Job? = null
    private var sessionsJob: Job? = null

    init {
        viewModelScope.launch {
            observeWorkspacesUseCase().collect { workspaces ->
                val selected = _uiState.value.selectedWorkspace
                val nextSelected = selected?.let { current ->
                    workspaces.firstOrNull { it.id == current.id }
                } ?: workspaces.firstOrNull()

                _uiState.update { it.copy(workspaces = workspaces, selectedWorkspace = nextSelected) }
                observePsychologists(nextSelected?.id)
            }
        }
    }

    fun selectWorkspace(workspace: Workspace) {
        _uiState.update {
            it.copy(
                selectedWorkspace = workspace,
                selectedPsychologist = null,
                psychologists = emptyList(),
                availabilities = emptyList(),
                blocks = emptyList(),
                sessions = emptyList(),
                slots = emptyList(),
                errorMessage = null
            )
        }
        observePsychologists(workspace.id)
    }

    fun selectPsychologist(psychologist: Psychologist) {
        _uiState.update { it.copy(selectedPsychologist = psychologist, errorMessage = null) }
        observeAgenda(psychologist.id)
    }

    fun onDateChanged(value: String) {
        _uiState.update { it.copy(date = maskDate(value), errorMessage = null) }
        _uiState.value.selectedPsychologist?.let { observeAgenda(it.id) }
    }

    fun toggleAvailabilityWeekday(weekday: Int) {
        if (weekday !in 1..7) return

        _uiState.update { state ->
            val selectedWeekdays = state.selectedAvailabilityWeekdays
            val nextSelectedWeekdays = if (weekday in selectedWeekdays) {
                selectedWeekdays - weekday
            } else {
                selectedWeekdays + weekday
            }

            state.copy(
                selectedAvailabilityWeekdays = nextSelectedWeekdays,
                errorMessage = null
            )
        }
    }

    fun onAvailabilityStartChanged(value: String) {
        _uiState.update { it.copy(availabilityStart = maskTime(value), errorMessage = null) }
    }

    fun onAvailabilityEndChanged(value: String) {
        _uiState.update { it.copy(availabilityEnd = maskTime(value), errorMessage = null) }
    }

    fun onAvailabilityDurationChanged(value: String) {
        _uiState.update { it.copy(availabilityDuration = value, errorMessage = null) }
    }

    fun onBlockStartChanged(value: String) {
        _uiState.update { it.copy(blockStart = maskTime(value), errorMessage = null) }
    }

    fun onBlockEndChanged(value: String) {
        _uiState.update { it.copy(blockEnd = maskTime(value), errorMessage = null) }
    }

    fun onBlockReasonChanged(value: String) {
        _uiState.update { it.copy(blockReason = value, errorMessage = null) }
    }

    fun saveAvailability() {
        val state = _uiState.value
        val psychologistId = state.selectedPsychologist?.id ?: 0

        viewModelScope.launch {
            if (state.selectedAvailabilityWeekdays.isEmpty()) {
                _uiState.update { it.copy(errorMessage = "Selecione pelo menos um dia da semana.") }
                return@launch
            }

            val orderedWeekdays = state.selectedAvailabilityWeekdays.sorted()
            for (weekday in orderedWeekdays) {
                when (
                    val result = saveAvailabilityUseCase(
                        psychologistId = psychologistId,
                        weekday = weekday.toString(),
                        startTime = state.availabilityStart,
                        endTime = state.availabilityEnd,
                        duration = state.availabilityDuration,
                        currentAvailability = null
                    )
                ) {
                    SaveAvailabilityResult.Success -> Unit
                    is SaveAvailabilityResult.Error -> {
                        _uiState.update { it.copy(errorMessage = result.message) }
                        return@launch
                    }
                }
            }

            _uiState.update { it.copy(errorMessage = null) }
        }
    }

    fun deleteAvailability(availability: Availability) {
        viewModelScope.launch {
            deleteAvailabilityUseCase(availability)
        }
    }

    fun saveBlock() {
        val state = _uiState.value
        val psychologistId = state.selectedPsychologist?.id ?: 0

        viewModelScope.launch {
            when (
                val result = saveScheduleBlockUseCase(
                    psychologistId = psychologistId,
                    date = state.date,
                    startTime = state.blockStart,
                    endTime = state.blockEnd,
                    reason = state.blockReason
                )
            ) {
                SaveScheduleBlockResult.Success -> {
                    _uiState.update {
                        it.copy(
                            blockStart = "",
                            blockEnd = "",
                            blockReason = "",
                            errorMessage = null
                        )
                    }
                }

                is SaveScheduleBlockResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun deleteBlock(block: ScheduleBlock) {
        viewModelScope.launch {
            deleteScheduleBlockUseCase(block)
        }
    }

    private fun observePsychologists(workspaceId: Long?) {
        psychologistsJob?.cancel()

        if (workspaceId == null || workspaceId <= 0) {
            _uiState.update { it.copy(psychologists = emptyList(), selectedPsychologist = null) }
            return
        }

        psychologistsJob = viewModelScope.launch {
            observePsychologistsUseCase(workspaceId).collect { psychologists ->
                val selected = _uiState.value.selectedPsychologist
                val nextSelected = selected?.let { current ->
                    psychologists.firstOrNull { it.id == current.id }
                } ?: psychologists.firstOrNull()

                _uiState.update { it.copy(psychologists = psychologists, selectedPsychologist = nextSelected) }
                observeAgenda(nextSelected?.id)
            }
        }
    }

    private fun observeAgenda(psychologistId: Long?) {
        availabilitiesJob?.cancel()
        blocksJob?.cancel()
        sessionsJob?.cancel()

        if (psychologistId == null || psychologistId <= 0) {
            _uiState.update {
                it.copy(availabilities = emptyList(), blocks = emptyList(), sessions = emptyList(), slots = emptyList())
            }
            return
        }

        availabilitiesJob = viewModelScope.launch {
            observeAvailabilitiesUseCase(psychologistId).collect { availabilities ->
                _uiState.update { it.copy(availabilities = availabilities) }
                updateSlots()
            }
        }

        val date = parseDate(_uiState.value.date) ?: return

        blocksJob = viewModelScope.launch {
            observeScheduleBlocksUseCase(psychologistId, date).collect { blocks ->
                _uiState.update { it.copy(blocks = blocks) }
                updateSlots()
            }
        }

        sessionsJob = viewModelScope.launch {
            observeTherapySessionsUseCase(psychologistId).collect { sessions ->
                _uiState.update { it.copy(sessions = sessions.filter { it.date == date }) }
                updateSlots()
            }
        }
    }

    private fun updateSlots() {
        val state = _uiState.value
        val date = parseDate(state.date) ?: return
        val weekday = weekdayFromDate(date)
        val availability = state.availabilities.firstOrNull { it.weekday == weekday }

        if (availability == null) {
            _uiState.update { it.copy(slots = emptyList()) }
            return
        }

        val slots = generateAgendaSlotsUseCase(
            startMinute = availability.startMinute,
            endMinute = availability.endMinute,
            durationMinutes = availability.sessionDurationMinutes,
            blocks = state.blocks,
            sessions = state.sessions
        )

        _uiState.update { it.copy(slots = slots) }
    }

    private fun parseDate(value: String): Long? {
        return try {
            dateFormat.parse(value.trim())?.time
        } catch (_: ParseException) {
            null
        }
    }

    private fun weekdayFromDate(date: Long): Int {
        val calendar = Calendar.getInstance().apply { timeInMillis = date }
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
    }

    private companion object {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
            isLenient = false
        }
    }
}
