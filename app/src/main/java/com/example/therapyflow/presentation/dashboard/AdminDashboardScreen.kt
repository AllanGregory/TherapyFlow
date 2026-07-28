package com.example.therapyflow.presentation.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.therapyflow.domain.model.User
import com.example.therapyflow.presentation.financial.FinancialScreen
import com.example.therapyflow.presentation.financial.FinancialViewModel
import com.example.therapyflow.presentation.patients.PatientsScreen
import com.example.therapyflow.presentation.patients.PatientsViewModel
import com.example.therapyflow.presentation.pix.PixScreen
import com.example.therapyflow.presentation.pix.PixViewModel
import com.example.therapyflow.presentation.reports.ReportsScreen
import com.example.therapyflow.presentation.reports.ReportsViewModel
import com.example.therapyflow.presentation.schedule.ScheduleScreen
import com.example.therapyflow.presentation.schedule.ScheduleViewModel
import com.example.therapyflow.presentation.settings.SettingsScreen
import com.example.therapyflow.presentation.settings.SettingsViewModel
import com.example.therapyflow.presentation.sessions.SessionsScreen
import com.example.therapyflow.presentation.sessions.SessionsViewModel
import com.example.therapyflow.presentation.whatsapp.WhatsAppScreen
import com.example.therapyflow.presentation.whatsapp.WhatsAppViewModel
import com.example.therapyflow.presentation.workspace.WorkspaceScreen
import com.example.therapyflow.presentation.workspace.WorkspaceViewModel
import com.example.therapyflow.ui.components.DashboardContentScaffold

@Composable
fun AdminDashboardScreen(
    user: User,
    psychologistDashboardViewModel: PsychologistDashboardViewModel,
    workspaceViewModel: WorkspaceViewModel,
    patientsViewModel: PatientsViewModel,
    sessionsViewModel: SessionsViewModel,
    scheduleViewModel: ScheduleViewModel,
    financialViewModel: FinancialViewModel,
    pixViewModel: PixViewModel,
    whatsAppViewModel: WhatsAppViewModel,
    reportsViewModel: ReportsViewModel,
    settingsViewModel: SettingsViewModel,
    canManageClinic: Boolean,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = remember(canManageClinic) { dashboardTabs(canManageClinic) }

    DashboardContentScaffold(
        title = if (canManageClinic) "Dashboard Administrador" else "Dashboard Psicólogo",
        subtitle = "Bem-vindo, ${user.name}.",
        tabs = tabs,
        selectedTabIndex = selectedTab,
        onTabSelected = { selectedTab = it },
        modifier = modifier
    ) {
            when (tabs[selectedTab]) {
                DashboardTab -> PsychologistDashboardScreen(viewModel = psychologistDashboardViewModel)
                WorkspaceTab -> WorkspaceScreen(viewModel = workspaceViewModel)
                PatientsTab -> PatientsScreen(viewModel = patientsViewModel)
                SessionsTab -> SessionsScreen(viewModel = sessionsViewModel)
                ScheduleTab -> ScheduleScreen(viewModel = scheduleViewModel)
                FinancialTab -> FinancialScreen(viewModel = financialViewModel)
                PixTab -> PixScreen(viewModel = pixViewModel, editable = true)
                WhatsAppTab -> WhatsAppScreen(viewModel = whatsAppViewModel)
                ReportsTab -> ReportsScreen(viewModel = reportsViewModel)
                else -> SettingsScreen(viewModel = settingsViewModel)
            }
    }
}

private const val DashboardTab = "Dashboard"
private const val WorkspaceTab = "Workspace"
private const val PatientsTab = "Pacientes"
private const val SessionsTab = "Sessões"
private const val ScheduleTab = "Agenda"
private const val FinancialTab = "Financeiro"
private const val PixTab = "PIX"
private const val WhatsAppTab = "WhatsApp"
private const val ReportsTab = "Relatórios"
private const val SettingsTab = "Configurações"

private fun dashboardTabs(canManageClinic: Boolean): List<String> {
    return buildList {
        add(DashboardTab)
        if (canManageClinic) add(WorkspaceTab)
        add(PatientsTab)
        add(SessionsTab)
        add(ScheduleTab)
        add(FinancialTab)
        add(PixTab)
        add(WhatsAppTab)
        add(ReportsTab)
        add(SettingsTab)
    }
}

private val adminTabs = listOf(
    "Workspace",
    "Pacientes",
    "Sessões",
    "Agenda",
    "Financeiro",
    "PIX",
    "WhatsApp",
    "Relatórios",
    "Configurações"
)
