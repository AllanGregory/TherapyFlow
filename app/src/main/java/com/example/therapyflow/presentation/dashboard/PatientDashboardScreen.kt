package com.example.therapyflow.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.therapyflow.domain.model.SessionStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.presentation.pix.PixScreen
import com.example.therapyflow.presentation.pix.PixViewModel
import com.example.therapyflow.ui.components.DashboardContentScaffold
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PatientDashboardScreen(
    viewModel: PatientDashboardViewModel,
    pixViewModel: PixViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }

    DashboardContentScaffold(
        title = "Dashboard Paciente",
        subtitle = uiState.patient?.name ?: "Paciente",
        tabs = patientTabs,
        selectedTabIndex = selectedTab,
        onTabSelected = { selectedTab = it },
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> summaryTab(uiState = uiState)
                1 -> todaySessionTab(
                    uiState = uiState,
                    onConfirm = viewModel::confirmPresence,
                    onCancel = viewModel::cancelPresence
                )
                2 -> historyTab(uiState = uiState)
                3 -> paymentsTab(uiState = uiState, pixViewModel = pixViewModel)
                else -> settingsTab(
                    uiState = uiState,
                    onNewPasswordChanged = viewModel::onNewPasswordChanged,
                    onNewPasswordConfirmationChanged = viewModel::onNewPasswordConfirmationChanged,
                    onChangePassword = viewModel::changePassword
                )
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.summaryTab(
    uiState: PatientDashboardUiState
) {
    item {
        PatientCharts(uiState = uiState)
    }

    item {
        Text(text = "Próxima sessão", style = MaterialTheme.typography.titleMedium)
    }

    item {
        uiState.nextSession?.let { session ->
            SessionRow(session = session)
        } ?: EmptyText("Nenhuma próxima sessão.")
    }

}

private fun androidx.compose.foundation.lazy.LazyListScope.todaySessionTab(
    uiState: PatientDashboardUiState,
    onConfirm: (TherapySession) -> Unit,
    onCancel: (TherapySession) -> Unit
) {
    val todaySessions = uiState.sessionHistory.filter { isToday(it.date) }

    if (todaySessions.isEmpty()) {
        item { EmptyText("Nenhuma sessão hoje.") }
    } else {
        items(todaySessions) { session ->
            TodaySessionRow(
                session = session,
                canConfirm = canConfirmPresence(session),
                onConfirm = { onConfirm(session) },
                onCancel = { onCancel(session) }
            )
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.historyTab(
    uiState: PatientDashboardUiState
) {
    item {
        Text(text = "Histórico", style = MaterialTheme.typography.titleMedium)
    }

    if (uiState.sessionHistory.isEmpty()) {
        item { EmptyText("Nenhuma sessão registrada.") }
    } else {
        val futureSessions = uiState.sessionHistory.filter { it.date >= startOfToday() }
        val completedSessions = uiState.sessionHistory.filter { it.status == SessionStatus.COMPLETED }
        val otherSessions = uiState.sessionHistory.filter { it !in futureSessions && it !in completedSessions }

        if (completedSessions.isNotEmpty()) {
            item { Text(text = "Sessões realizadas", style = MaterialTheme.typography.titleSmall) }
            items(completedSessions) { session -> SessionRow(session = session, showDetails = true) }
        }

        if (futureSessions.isNotEmpty()) {
            item { Text(text = "Sessões futuras", style = MaterialTheme.typography.titleSmall) }
            items(futureSessions) { session -> SessionRow(session = session, showDetails = true) }
        }

        if (otherSessions.isNotEmpty()) {
            item { Text(text = "Outras sessões", style = MaterialTheme.typography.titleSmall) }
            items(otherSessions) { session -> SessionRow(session = session, showDetails = true) }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.paymentsTab(
    uiState: PatientDashboardUiState,
    pixViewModel: PixViewModel
) {
    item {
        MetricGrid(uiState = uiState)
    }

    item {
        PixScreen(viewModel = pixViewModel, editable = false)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.settingsTab(
    uiState: PatientDashboardUiState,
    onNewPasswordChanged: (String) -> Unit,
    onNewPasswordConfirmationChanged: (String) -> Unit,
    onChangePassword: () -> Unit
) {
    item {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Configurações", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = uiState.newPassword,
                    onValueChange = onNewPasswordChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nova senha") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(
                    value = uiState.newPasswordConfirmation,
                    onValueChange = onNewPasswordConfirmationChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Confirmar senha") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                Button(onClick = onChangePassword) {
                    Text("Alterar senha")
                }
                uiState.passwordMessage?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                uiState.passwordErrorMessage?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun PatientCharts(uiState: PatientDashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DashboardBarChart(
            title = "Sessões por mês",
            items = uiState.sessionHistory
                .groupBy { monthLabel(it.date) }
                .map { (month, sessions) ->
                    DashboardChartItem(
                        label = month,
                        value = sessions.size.toFloat(),
                        displayValue = sessions.size.toString()
                    )
                }
                .take(6)
        )
        DashboardBarChart(
            title = "Histórico anual",
            items = uiState.sessionHistory
                .groupBy { yearLabel(it.date) }
                .map { (year, sessions) ->
                    DashboardChartItem(
                        label = year,
                        value = sessions.size.toFloat(),
                        displayValue = sessions.size.toString()
                    )
                },
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun MetricGrid(uiState: PatientDashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(
                title = "Sessões",
                value = uiState.sessionCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Status financeiro",
                value = uiState.financialStatus,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(
                title = "Pago",
                value = formatMoney(uiState.paidAmountInCents),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Pendente",
                value = formatMoney(uiState.pendingAmountInCents),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(text = value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SessionRow(
    session: TherapySession,
    showDetails: Boolean = false
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${dateFormat.format(session.date)} ${formatTime(session.startMinute)}",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "${session.durationMinutes} min - ${formatMoney(session.priceInCents)} - ${session.status} - ${session.paymentStatus}",
                style = MaterialTheme.typography.bodyMedium
            )
            if (showDetails) {
                Text(text = "Status: ${session.status}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Pagamento: ${session.paymentStatus}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Observações: ${session.notes.ifBlank { "Sem observações" }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TodaySessionRow(
    session: TherapySession,
    canConfirm: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SessionRow(session = session)
            if (canConfirm) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onConfirm,
                        enabled = session.status != SessionStatus.CONFIRMED
                    ) {
                        Text("Confirmar presença")
                    }
                    TextButton(
                        onClick = onCancel,
                        enabled = session.status != SessionStatus.CANCELED
                    ) {
                        Text("Cancelar presença")
                    }
                }
            } else {
                Text(
                    text = "Confirmação indisponível após o horário da sessão.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun formatTime(startMinute: Int): String {
    val hour = startMinute / 60
    val minute = startMinute % 60
    return "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
}

private fun formatMoney(valueInCents: Long): String {
    return "R$ %.2f".format(Locale("pt", "BR"), valueInCents / 100.0)
}

private fun monthLabel(value: Long): String {
    return SimpleDateFormat("MM/yyyy", Locale("pt", "BR")).format(value)
}

private fun yearLabel(value: Long): String {
    return SimpleDateFormat("yyyy", Locale("pt", "BR")).format(value)
}

private fun isToday(value: Long): Boolean {
    return value == startOfToday()
}

private fun canConfirmPresence(session: TherapySession): Boolean {
    if (!isToday(session.date)) return false
    val calendar = Calendar.getInstance()
    val currentMinute = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
    return session.startMinute > currentMinute
}

private fun startOfToday(): Long {
    return Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private val patientTabs = listOf("Início", "Sessão de Hoje", "Histórico", "Pagamentos", "Configurações")

private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
