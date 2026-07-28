package com.example.therapyflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.therapyflow.di.AppContainer
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.domain.model.UserRole
import com.example.therapyflow.presentation.dashboard.AdminDashboardScreen
import com.example.therapyflow.presentation.dashboard.PatientDashboardScreen
import com.example.therapyflow.presentation.dashboard.PatientDashboardViewModel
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
import com.example.therapyflow.ui.components.TherapyFlowLogo
import com.example.therapyflow.ui.theme.TherapyFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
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
                        seedLoginUsersUseCase = appContainer.seedLoginUsersUseCase,
                        activatePatientAccountUseCase = appContainer.activatePatientAccountUseCase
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
                        AuthenticatedScaffold(
                            onLogout = {
                                authenticatedUser = null
                                loginViewModel.logout()
                            }
                        ) { modifier ->
                            when (user.role) {
                                UserRole.ADMIN -> AdminDashboardRoute(
                                    user = user,
                                    appContainer = appContainer,
                                    pixViewModel = pixViewModel,
                                    settingsViewModel = settingsViewModel,
                                    canManageClinic = true,
                                    modifier = modifier
                                )
                                UserRole.PSYCHOLOGIST -> AdminDashboardRoute(
                                    user = user,
                                    appContainer = appContainer,
                                    pixViewModel = pixViewModel,
                                    settingsViewModel = settingsViewModel,
                                    canManageClinic = false,
                                    modifier = modifier
                                )
                                UserRole.PATIENT -> {
                                    val patientDashboardViewModel = remember(user.id) {
                                        PatientDashboardViewModel(
                                            user = user,
                                            observePatientDashboardUseCase = appContainer.observePatientDashboardUseCase,
                                            changePatientPasswordUseCase = appContainer.changePatientPasswordUseCase
                                        )
                                    }

                                    PatientDashboardScreen(
                                        viewModel = patientDashboardViewModel,
                                        pixViewModel = pixViewModel,
                                        modifier = modifier
                                    )
                                }
                                else -> AdminDashboardRoute(
                                    user = user,
                                    appContainer = appContainer,
                                    pixViewModel = pixViewModel,
                                    settingsViewModel = settingsViewModel,
                                    canManageClinic = false,
                                    modifier = modifier
                                )
                            }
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
    settingsViewModel: SettingsViewModel,
    canManageClinic: Boolean,
    modifier: Modifier = Modifier
) {
    val psychologistDashboardViewModel = remember(user.id) {
        PsychologistDashboardViewModel(
            user = user,
            observePsychologistsUseCase = appContainer.observePsychologistsUseCase,
            observePsychologistDashboardUseCase = appContainer.observePsychologistDashboardUseCase
        )
    }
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
            deletePatientUseCase = appContainer.deletePatientUseCase,
            regeneratePatientActivationCodeUseCase = appContainer.regeneratePatientActivationCodeUseCase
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
        psychologistDashboardViewModel = psychologistDashboardViewModel,
        workspaceViewModel = workspaceViewModel,
        patientsViewModel = patientsViewModel,
        sessionsViewModel = sessionsViewModel,
        scheduleViewModel = scheduleViewModel,
        financialViewModel = financialViewModel,
        pixViewModel = pixViewModel,
        whatsAppViewModel = whatsAppViewModel,
        reportsViewModel = reportsViewModel,
        settingsViewModel = settingsViewModel,
        canManageClinic = canManageClinic,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedScaffold(
    onLogout: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TherapyFlowLogo(
                        modifier = Modifier
                            .size(width = 90.dp, height = 60.dp),
                        horizontal = false
                    )
                },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Sair")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            content(Modifier)
        }
    }
}
