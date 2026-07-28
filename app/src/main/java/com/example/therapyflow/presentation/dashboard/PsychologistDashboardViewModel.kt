package com.example.therapyflow.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.usecase.ObservePsychologistDashboardUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PsychologistDashboardViewModel(
    private val user: User,
    private val observePsychologistsUseCase: ObservePsychologistsUseCase,
    private val observePsychologistDashboardUseCase: ObservePsychologistDashboardUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(PsychologistDashboardUiState())
    val uiState: StateFlow<PsychologistDashboardUiState> = _uiState.asStateFlow()

    private var dashboardJob: Job? = null

    init {
        viewModelScope.launch {
            observePsychologistsUseCase(user.workspaceId).collect { psychologists ->
                val psychologist = psychologists.firstOrNull { it.email == user.email }
                    ?: psychologists.firstOrNull()

                if (psychologist == null) {
                    dashboardJob?.cancel()
                    _uiState.update {
                        PsychologistDashboardUiState(
                            emptyMessage = "Cadastre um psicólogo no workspace para visualizar o dashboard."
                        )
                    }
                    return@collect
                }

                _uiState.update {
                    it.copy(
                        psychologist = psychologist,
                        emptyMessage = null
                    )
                }
                observeDashboard(psychologist.id)
            }
        }
    }

    private fun observeDashboard(psychologistId: Long) {
        dashboardJob?.cancel()
        dashboardJob = viewModelScope.launch {
            observePsychologistDashboardUseCase(psychologistId).collect { dashboard ->
                _uiState.update {
                    it.copy(
                        todaySessions = dashboard.todaySessions,
                        upcomingSessions = dashboard.upcomingSessions,
                        todayEarningsInCents = dashboard.todayEarningsInCents,
                        monthEarningsInCents = dashboard.monthEarningsInCents,
                        workedMinutes = dashboard.workedMinutes,
                        overduePatients = dashboard.overduePatients
                    )
                }
            }
        }
    }
}
