package com.example.therapyflow.presentation.financial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.ui.components.EmptyStateText
import com.example.therapyflow.ui.components.SelectorCard
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun FinancialScreen(
    viewModel: FinancialViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    FinancialContent(
        uiState = uiState,
        onSelectWorkspace = viewModel::selectWorkspace,
        onSelectPsychologist = viewModel::selectPsychologist,
        onStartDateChanged = viewModel::onStartDateChanged,
        onEndDateChanged = viewModel::onEndDateChanged,
        onMarkPaid = viewModel::markPaid,
        onMarkPending = viewModel::markPending,
        modifier = modifier
    )
}

@Composable
private fun FinancialContent(
    uiState: FinancialUiState,
    onSelectWorkspace: (Workspace) -> Unit,
    onSelectPsychologist: (Psychologist) -> Unit,
    onStartDateChanged: (String) -> Unit,
    onEndDateChanged: (String) -> Unit,
    onMarkPaid: (TherapySession) -> Unit,
    onMarkPending: (TherapySession) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Financeiro", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Pagamentos, pendências e ganhos por período.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            SelectorCard(
                title = "Workspace",
                emptyText = "Cadastre um workspace.",
                selectedText = uiState.selectedWorkspace?.name,
                items = uiState.workspaces,
                itemLabel = { it.name },
                onSelect = onSelectWorkspace
            )
        }

        item {
            SelectorCard(
                title = "Psicólogo",
                emptyText = "Cadastre um psicólogo.",
                selectedText = uiState.selectedPsychologist?.name,
                items = uiState.psychologists,
                itemLabel = { it.name },
                onSelect = onSelectPsychologist
            )
        }

        item {
            PeriodCard(
                startDate = uiState.startDate,
                endDate = uiState.endDate,
                onStartDateChanged = onStartDateChanged,
                onEndDateChanged = onEndDateChanged
            )
        }

        item {
            SummaryGrid(uiState = uiState)
        }

        item {
            Text(text = "Sessões pendentes", style = MaterialTheme.typography.titleMedium)
        }

        if (uiState.pendingSessions.isEmpty()) {
            item { EmptyStateText("Nenhuma sessão pendente.") }
        } else {
            items(uiState.pendingSessions) { session ->
                FinancialSessionRow(
                    session = session,
                    onMarkPaid = onMarkPaid,
                    onMarkPending = onMarkPending
                )
            }
        }

        item {
            Text(text = "Sessões pagas", style = MaterialTheme.typography.titleMedium)
        }

        if (uiState.paidSessions.isEmpty()) {
            item { EmptyStateText("Nenhuma sessão paga.") }
        } else {
            items(uiState.paidSessions) { session ->
                FinancialSessionRow(
                    session = session,
                    onMarkPaid = onMarkPaid,
                    onMarkPending = onMarkPending
                )
            }
        }
    }
}

@Composable
private fun PeriodCard(
    startDate: String,
    endDate: String,
    onStartDateChanged: (String) -> Unit,
    onEndDateChanged: (String) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = startDate,
                onValueChange = onStartDateChanged,
                modifier = Modifier.weight(1f),
                label = { Text("Início") },
                placeholder = { Text("dd/MM/aaaa") },
                singleLine = true
            )
            OutlinedTextField(
                value = endDate,
                onValueChange = onEndDateChanged,
                modifier = Modifier.weight(1f),
                label = { Text("Fim") },
                placeholder = { Text("dd/MM/aaaa") },
                singleLine = true
            )
        }
    }
}

@Composable
private fun SummaryGrid(uiState: FinancialUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("Valor total", formatMoney(uiState.totalAmountInCents), Modifier.weight(1f))
            MetricCard("Recebido", formatMoney(uiState.paidAmountInCents), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("Pendente", formatMoney(uiState.pendingAmountInCents), Modifier.weight(1f))
            MetricCard("Pagas/Pendentes", "${uiState.paidSessions.size}/${uiState.pendingSessions.size}", Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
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
private fun FinancialSessionRow(
    session: TherapySession,
    onMarkPaid: (TherapySession) -> Unit,
    onMarkPending: (TherapySession) -> Unit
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
                text = "${formatMoney(session.priceInCents)} - ${session.paymentStatus}",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onMarkPaid(session) },
                    enabled = session.paymentStatus != SessionPaymentStatus.PAID
                ) {
                    Text("Marcar pago")
                }
                TextButton(
                    onClick = { onMarkPending(session) },
                    enabled = session.paymentStatus == SessionPaymentStatus.PAID
                ) {
                    Text("Marcar pendente")
                }
            }
        }
    }
}

private fun formatTime(startMinute: Int): String {
    val hour = startMinute / 60
    val minute = startMinute % 60
    return "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
}

private fun formatMoney(valueInCents: Long): String {
    return "R$ %.2f".format(Locale("pt", "BR"), valueInCents / 100.0)
}

private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
