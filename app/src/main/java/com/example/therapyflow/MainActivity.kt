package com.example.therapyflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.therapyflow.di.AppContainer
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.model.UserRole
import com.example.therapyflow.presentation.dashboard.AdminDashboardScreen
import com.example.therapyflow.presentation.dashboard.PatientDashboardScreen
import com.example.therapyflow.presentation.dashboard.PatientDashboardViewModel
import com.example.therapyflow.presentation.dashboard.PsychologistDashboardScreen
import com.example.therapyflow.presentation.dashboard.PsychologistDashboardViewModel
import com.example.therapyflow.presentation.financial.FinancialViewModel
import com.example.therapyflow.presentation.login.LoginScreen
import com.example.therapyflow.presentation.login.LoginViewModel
import com.example.therapyflow.presentation.patients.PatientsViewModel
import com.example.therapyflow.presentation.pix.PixViewModel
import com.example.therapyflow.presentation.reports.ReportsViewModel
import com.example.therapyflow.presentation.schedule.ScheduleViewModel
import com.example.therapyflow.presentation.settings.SettingsViewModel
import com.example.therapyflow.presentation.sessions.SessionsViewModel
import com.example.therapyflow.presentation.whatsapp.WhatsAppViewModel
import com.example.therapyflow.presentation.workspace.WorkspaceViewModel
import com.example.therapyflow.ui.theme.TherapyFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appContainer = remember { AppContainer(applicationContext) }
            val settingsViewModel = remember {
                SettingsViewModel(
                    observeAppSettingsUseCase = appContainer.observeAppSettingsUseCase,
                    saveAppSettingsUseCase = appContainer.saveAppSettingsUseCase,
                    createBackupUseCase = appContainer.createBackupUseCase,
                    restoreBackupUseCase = appContainer.restoreBackupUseCase
                )
            }
            val settingsUiState by settingsViewModel.uiState.collectAsState()

            TherapyFlowTheme(darkTheme = settingsUiState.darkTheme) {
                val loginViewModel = remember {
                    LoginViewModel(
                        loginUseCase = appContainer.loginUseCase,
                        seedLoginUsersUseCase = appContainer.seedLoginUsersUseCase
                    )
                }
                val pixViewModel = remember {
                    PixViewModel(
                        observePixSettingsUseCase = appContainer.observePixSettingsUseCase,
                        savePixSettingsUseCase = appContainer.savePixSettingsUseCase,
                        generatePixCopyPasteUseCase = appContainer.generatePixCopyPasteUseCase
                    )
                }
                val loginUiState by loginViewModel.uiState.collectAsState()
                var authenticatedUser by remember { mutableStateOf<User?>(null) }

                when (val user = authenticatedUser ?: loginUiState.authenticatedUser) {
                    null -> {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onLoginSuccess = { authenticatedUser = it }
                        )
                    }

                    else -> {
                        when (user.role) {
                            UserRole.ADMIN -> AdminDashboardRoute(
                                user = user,
                                appContainer = appContainer,
                                pixViewModel = pixViewModel,
                                settingsViewModel = settingsViewModel
                            )
                            UserRole.PSYCHOLOGIST -> {
                                val psychologistDashboardViewModel = remember(user.id) {
                                    PsychologistDashboardViewModel(
                                        user = user,
                                        observePsychologistsUseCase = appContainer.observePsychologistsUseCase,
                                        observePsychologistDashboardUseCase = appContainer.observePsychologistDashboardUseCase
                                    )
                                }

                                PsychologistDashboardScreen(viewModel = psychologistDashboardViewModel)
                            }
                            UserRole.PATIENT -> {
                                val patientDashboardViewModel = remember(user.id) {
                                    PatientDashboardViewModel(
                                        user = user,
                                        observePatientDashboardUseCase = appContainer.observePatientDashboardUseCase
                                    )
                                }

                                PatientDashboardScreen(
                                    viewModel = patientDashboardViewModel,
                                    pixViewModel = pixViewModel
                                )
                            }
                            else -> AdminDashboardRoute(
                                user = user,
                                appContainer = appContainer,
                                pixViewModel = pixViewModel,
                                settingsViewModel = settingsViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardRoute(
    user: User,
    appContainer: AppContainer,
    pixViewModel: PixViewModel,
    settingsViewModel: SettingsViewModel
) {
    val workspaceViewModel = remember {
        WorkspaceViewModel(
            observeWorkspacesUseCase = appContainer.observeWorkspacesUseCase,
            saveWorkspaceUseCase = appContainer.saveWorkspaceUseCase,
            deleteWorkspaceUseCase = appContainer.deleteWorkspaceUseCase,
            observePsychologistsUseCase = appContainer.observePsychologistsUseCase,
            savePsychologistUseCase = appContainer.savePsychologistUseCase,
            deletePsychologistUseCase = appContainer.deletePsychologistUseCase
        )
    }
    val patientsViewModel = remember {
        PatientsViewModel(
            observeWorkspacesUseCase = appContainer.observeWorkspacesUseCase,
            observePsychologistsUseCase = appContainer.observePsychologistsUseCase,
            observePatientsUseCase = appContainer.observePatientsUseCase,
            savePatientUseCase = appContainer.savePatientUseCase,
            deletePatientUseCase = appContainer.deletePatientUseCase
        )
    }
    val sessionsViewModel = remember {
        SessionsViewModel(
            observeWorkspacesUseCase = appContainer.observeWorkspacesUseCase,
            observePsychologistsUseCase = appContainer.observePsychologistsUseCase,
            observePatientsUseCase = appContainer.observePatientsUseCase,
            observeTherapySessionsUseCase = appContainer.observeTherapySessionsUseCase,
            saveTherapySessionUseCase = appContainer.saveTherapySessionUseCase,
            deleteTherapySessionUseCase = appContainer.deleteTherapySessionUseCase,
            observeAppSettingsUseCase = appContainer.observeAppSettingsUseCase
        )
    }
    val scheduleViewModel = remember {
        ScheduleViewModel(
            observeWorkspacesUseCase = appContainer.observeWorkspacesUseCase,
            observePsychologistsUseCase = appContainer.observePsychologistsUseCase,
            observeAvailabilitiesUseCase = appContainer.observeAvailabilitiesUseCase,
            saveAvailabilityUseCase = appContainer.saveAvailabilityUseCase,
            deleteAvailabilityUseCase = appContainer.deleteAvailabilityUseCase,
            observeScheduleBlocksUseCase = appContainer.observeScheduleBlocksUseCase,
            saveScheduleBlockUseCase = appContainer.saveScheduleBlockUseCase,
            deleteScheduleBlockUseCase = appContainer.deleteScheduleBlockUseCase,
            observeTherapySessionsUseCase = appContainer.observeTherapySessionsUseCase,
            generateAgendaSlotsUseCase = appContainer.generateAgendaSlotsUseCase
        )
    }
    val financialViewModel = remember {
        FinancialViewModel(
            observeWorkspacesUseCase = appContainer.observeWorkspacesUseCase,
            observePsychologistsUseCase = appContainer.observePsychologistsUseCase,
            observeFinancialSummaryUseCase = appContainer.observeFinancialSummaryUseCase,
            updateSessionPaymentUseCase = appContainer.updateSessionPaymentUseCase
        )
    }
    val whatsAppViewModel = remember {
        WhatsAppViewModel(
            observeWorkspacesUseCase = appContainer.observeWorkspacesUseCase,
            observePsychologistsUseCase = appContainer.observePsychologistsUseCase,
            observePatientsUseCase = appContainer.observePatientsUseCase,
            observeTherapySessionsUseCase = appContainer.observeTherapySessionsUseCase,
            observeWhatsAppSchedulesUseCase = appContainer.observeWhatsAppSchedulesUseCase,
            saveWhatsAppScheduleUseCase = appContainer.saveWhatsAppScheduleUseCase,
            deleteWhatsAppScheduleUseCase = appContainer.deleteWhatsAppScheduleUseCase,
            buildWhatsAppMessagesUseCase = appContainer.buildWhatsAppMessagesUseCase
        )
    }
    val reportsViewModel = remember {
        ReportsViewModel(
            observeWorkspacesUseCase = appContainer.observeWorkspacesUseCase,
            observePsychologistsUseCase = appContainer.observePsychologistsUseCase,
            observePatientsUseCase = appContainer.observePatientsUseCase,
            observeFinancialSummaryUseCase = appContainer.observeFinancialSummaryUseCase,
            buildReportSummaryUseCase = appContainer.buildReportSummaryUseCase,
            exportReportCsvUseCase = appContainer.exportReportCsvUseCase,
            exportReportPdfUseCase = appContainer.exportReportPdfUseCase,
            exportIrReceiptUseCase = appContainer.exportIrReceiptUseCase
        )
    }

    AdminDashboardScreen(
        user = user,
        workspaceViewModel = workspaceViewModel,
        patientsViewModel = patientsViewModel,
        sessionsViewModel = sessionsViewModel,
        scheduleViewModel = scheduleViewModel,
        financialViewModel = financialViewModel,
        pixViewModel = pixViewModel,
        whatsAppViewModel = whatsAppViewModel,
        reportsViewModel = reportsViewModel,
        settingsViewModel = settingsViewModel
    )
}
