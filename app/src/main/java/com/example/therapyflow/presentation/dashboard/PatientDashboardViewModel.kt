package com.example.therapyflow.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.usecase.ObservePatientDashboardUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PatientDashboardViewModel(
    private val user: User,
    private val observePatientDashboardUseCase: ObservePatientDashboardUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(PatientDashboardUiState())
    val uiState: StateFlow<PatientDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observePatientDashboardUseCase(user).collect { dashboard ->
                _uiState.update {
                    it.copy(
                        patient = dashboard.patient,
                        nextSession = dashboard.nextSession,
                        sessionHistory = dashboard.sessionHistory,
                        sessionCount = dashboard.sessionCount,
                        paidAmountInCents = dashboard.paidAmountInCents,
                        pendingAmountInCents = dashboard.pendingAmountInCents,
                        financialStatus = dashboard.financialStatus
                    )
                }
            }
        }
    }
}
