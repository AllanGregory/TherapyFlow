package com.example.therapyflow.presentation.financial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.usecase.ObserveFinancialSummaryUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistsUseCase
import com.example.therapyflow.domain.usecase.ObserveWorkspacesUseCase
import com.example.therapyflow.domain.usecase.UpdateSessionPaymentUseCase
import com.example.therapyflow.ui.components.maskDate
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FinancialViewModel(
    private val observeWorkspacesUseCase: ObserveWorkspacesUseCase,
    private val observePsychologistsUseCase: ObservePsychologistsUseCase,
    private val observeFinancialSummaryUseCase: ObserveFinancialSummaryUseCase,
    private val updateSessionPaymentUseCase: UpdateSessionPaymentUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        FinancialUiState(
            startDate = monthStart(),
            endDate = today()
        )
    )
    val uiState: StateFlow<FinancialUiState> = _uiState.asStateFlow()

    private var psychologistsJob: Job? = null
    private var summaryJob: Job? = null

    init {
        viewModelScope.launch {
            observeWorkspacesUseCase().collect { workspaces ->
                val selected = _uiState.value.selectedWorkspace
                val nextSelected = selected?.let { current ->
                    workspaces.firstOrNull { it.id == current.id }
                } ?: workspaces.firstOrNull()

                _uiState.update {
                    it.copy(
                        workspaces = workspaces,
                        selectedWorkspace = nextSelected
                    )
                }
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
                sessions = emptyList(),
                paidSessions = emptyList(),
                pendingSessions = emptyList()
            )
        }
        observePsychologists(workspace.id)
    }

    fun selectPsychologist(psychologist: Psychologist) {
        _uiState.update { it.copy(selectedPsychologist = psychologist) }
        observeSummary(psychologist.id)
    }

    fun onStartDateChanged(value: String) {
        _uiState.update { it.copy(startDate = maskDate(value)) }
        _uiState.value.selectedPsychologist?.let { observeSummary(it.id) }
    }

    fun onEndDateChanged(value: String) {
        _uiState.update { it.copy(endDate = maskDate(value)) }
        _uiState.value.selectedPsychologist?.let { observeSummary(it.id) }
    }

    fun markPaid(session: TherapySession) {
        viewModelScope.launch {
            updateSessionPaymentUseCase(session = session, isPaid = true)
        }
    }

    fun markPending(session: TherapySession) {
        viewModelScope.launch {
            updateSessionPaymentUseCase(session = session, isPaid = false)
        }
    }

    private fun observePsychologists(workspaceId: Long?) {
        psychologistsJob?.cancel()
        summaryJob?.cancel()

        if (workspaceId == null || workspaceId <= 0) {
            _uiState.update {
                it.copy(
                    psychologists = emptyList(),
                    selectedPsychologist = null
                )
            }
            return
        }

        psychologistsJob = viewModelScope.launch {
            observePsychologistsUseCase(workspaceId).collect { psychologists ->
                val selected = _uiState.value.selectedPsychologist
                val nextSelected = selected?.let { current ->
                    psychologists.firstOrNull { it.id == current.id }
                } ?: psychologists.firstOrNull()

                _uiState.update {
                    it.copy(
                        psychologists = psychologists,
                        selectedPsychologist = nextSelected
                    )
                }
                observeSummary(nextSelected?.id)
            }
        }
    }

    private fun observeSummary(psychologistId: Long?) {
        summaryJob?.cancel()

        if (psychologistId == null || psychologistId <= 0) {
            _uiState.update {
                it.copy(
                    sessions = emptyList(),
                    paidSessions = emptyList(),
                    pendingSessions = emptyList(),
                    totalAmountInCents = 0,
                    paidAmountInCents = 0,
                    pendingAmountInCents = 0
                )
            }
            return
        }

        summaryJob = viewModelScope.launch {
            val state = _uiState.value
            observeFinancialSummaryUseCase(
                psychologistId = psychologistId,
                startDate = state.startDate,
                endDate = state.endDate
            ).collect { summary ->
                _uiState.update {
                    it.copy(
                        sessions = summary.sessions,
                        paidSessions = summary.paidSessions,
                        pendingSessions = summary.pendingSessions,
                        totalAmountInCents = summary.totalAmountInCents,
                        paidAmountInCents = summary.paidAmountInCents,
                        pendingAmountInCents = summary.pendingAmountInCents
                    )
                }
            }
        }
    }

    private companion object {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))

        fun today(): String {
            return dateFormat.format(System.currentTimeMillis())
        }

        fun monthStart(): String {
            return dateFormat.format(
                Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                }.time
            )
        }
    }
}
