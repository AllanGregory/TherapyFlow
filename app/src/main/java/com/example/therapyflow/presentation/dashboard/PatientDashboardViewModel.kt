package com.example.therapyflow.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.usecase.ChangePatientPasswordResult
import com.example.therapyflow.domain.usecase.ChangePatientPasswordUseCase
import com.example.therapyflow.domain.usecase.ObservePatientDashboardUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PatientDashboardViewModel(
    private val user: User,
    private val observePatientDashboardUseCase: ObservePatientDashboardUseCase,
    private val changePatientPasswordUseCase: ChangePatientPasswordUseCase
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

    fun confirmPresence(session: TherapySession) {
        viewModelScope.launch {
            observePatientDashboardUseCase.confirmPresence(session)
        }
    }

    fun cancelPresence(session: TherapySession) {
        viewModelScope.launch {
            observePatientDashboardUseCase.cancelPresence(session)
        }
    }

    fun onNewPasswordChanged(password: String) {
        _uiState.update {
            it.copy(
                newPassword = password,
                passwordMessage = null,
                passwordErrorMessage = null
            )
        }
    }

    fun onNewPasswordConfirmationChanged(password: String) {
        _uiState.update {
            it.copy(
                newPasswordConfirmation = password,
                passwordMessage = null,
                passwordErrorMessage = null
            )
        }
    }

    fun changePassword() {
        val state = _uiState.value
        viewModelScope.launch {
            when (
                val result = changePatientPasswordUseCase(
                    user = user,
                    newPassword = state.newPassword,
                    passwordConfirmation = state.newPasswordConfirmation
                )
            ) {
                ChangePatientPasswordResult.Success -> {
                    _uiState.update {
                        it.copy(
                            newPassword = "",
                            newPasswordConfirmation = "",
                            passwordMessage = "Senha alterada.",
                            passwordErrorMessage = null
                        )
                    }
                }

                is ChangePatientPasswordResult.Error -> {
                    _uiState.update {
                        it.copy(
                            passwordMessage = null,
                            passwordErrorMessage = result.message
                        )
                    }
                }
            }
        }
    }
}
