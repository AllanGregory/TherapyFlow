package com.example.therapyflow.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

@Composable
fun AdminDashboardScreen(
    user: User,
    workspaceViewModel: WorkspaceViewModel,
    patientsViewModel: PatientsViewModel,
    sessionsViewModel: SessionsViewModel,
    scheduleViewModel: ScheduleViewModel,
    financialViewModel: FinancialViewModel,
    pixViewModel: PixViewModel,
    whatsAppViewModel: WhatsAppViewModel,
    reportsViewModel: ReportsViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Dashboard Administrador",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Bem-vindo, ${user.name}.",
                style = MaterialTheme.typography.bodyLarge
            )
            ScrollableTabRow(selectedTabIndex = selectedTab) {
                adminTabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label) }
                    )
                }
            }

            when (selectedTab) {
                0 -> WorkspaceScreen(viewModel = workspaceViewModel)
                1 -> PatientsScreen(viewModel = patientsViewModel)
                2 -> SessionsScreen(viewModel = sessionsViewModel)
                3 -> ScheduleScreen(viewModel = scheduleViewModel)
                4 -> FinancialScreen(viewModel = financialViewModel)
                5 -> PixScreen(viewModel = pixViewModel, editable = true)
                6 -> WhatsAppScreen(viewModel = whatsAppViewModel)
                7 -> ReportsScreen(viewModel = reportsViewModel)
                else -> SettingsScreen(viewModel = settingsViewModel)
            }
        }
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
    "Relatorios",
    "Configurações"
)
