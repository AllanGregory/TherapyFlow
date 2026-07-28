package com.example.therapyflow.presentation.sessions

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.SessionStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.ui.components.SelectorCard
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SessionsScreen(
    viewModel: SessionsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    SessionsContent(
        uiState = uiState,
        onSelectWorkspace = viewModel::selectWorkspace,
        onSelectPsychologist = viewModel::selectPsychologist,
        onSelectPatient = viewModel::selectPatient,
        onDateChanged = viewModel::onDateChanged,
        onTimeChanged = viewModel::onTimeChanged,
        onDurationChanged = viewModel::onDurationChanged,
        onPriceChanged = viewModel::onPriceChanged,
        onStatusChanged = viewModel::onStatusChanged,
        onPaidChanged = viewModel::onPaidChanged,
        onNotesChanged = viewModel::onNotesChanged,
        onSaveSession = viewModel::saveSession,
        onEditSession = viewModel::editSession,
        onDeleteSession = viewModel::deleteSession,
        modifier = modifier
    )
}

@Composable
private fun SessionsContent(
    uiState: SessionsUiState,
    onSelectWorkspace: (Workspace) -> Unit,
    onSelectPsychologist: (Psychologist) -> Unit,
    onSelectPatient: (Patient) -> Unit,
    onDateChanged: (String) -> Unit,
    onTimeChanged: (String) -> Unit,
    onDurationChanged: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    onStatusChanged: (String) -> Unit,
    onPaidChanged: (Boolean) -> Unit,
    onNotesChanged: (String) -> Unit,
    onSaveSession: () -> Unit,
    onEditSession: (TherapySession) -> Unit,
    onDeleteSession: (TherapySession) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Sessões",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Registro simples de sessões por paciente e psicólogo.",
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
            SelectorCard(
                title = "Paciente",
                emptyText = "Cadastre um paciente para este psicólogo.",
                selectedText = uiState.selectedPatient?.name,
                items = uiState.patients,
                itemLabel = { it.name },
                onSelect = onSelectPatient
            )
        }

        item {
            SessionForm(
                uiState = uiState,
                onDateChanged = onDateChanged,
                onTimeChanged = onTimeChanged,
                onDurationChanged = onDurationChanged,
                onPriceChanged = onPriceChanged,
                onStatusChanged = onStatusChanged,
                onPaidChanged = onPaidChanged,
                onNotesChanged = onNotesChanged,
                onSaveSession = onSaveSession
            )
        }

        uiState.errorMessage?.let { message ->
            item {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        items(uiState.sessions) { session ->
            SessionRow(
                session = session,
                patientName = uiState.patients.firstOrNull { it.id == session.patientId }?.name.orEmpty(),
                onEditSession = onEditSession,
                onDeleteSession = onDeleteSession
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionForm(
    uiState: SessionsUiState,
    onDateChanged: (String) -> Unit,
    onTimeChanged: (String) -> Unit,
    onDurationChanged: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    onStatusChanged: (String) -> Unit,
    onPaidChanged: (Boolean) -> Unit,
    onNotesChanged: (String) -> Unit,
    onSaveSession: () -> Unit
) {
    var statusExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.date,
                onValueChange = onDateChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Data") },
                placeholder = { Text("dd/MM/aaaa") },
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.time,
                onValueChange = onTimeChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Hora") },
                placeholder = { Text("HH:mm") },
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.duration,
                onValueChange = onDurationChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Duração em minutos") },
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.price,
                onValueChange = onPriceChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Valor") },
                placeholder = { Text("150,00") },
                singleLine = true
            )
            ExposedDropdownMenuBox(
                expanded = statusExpanded,
                onExpandedChange = { statusExpanded = !statusExpanded }
            ) {
                OutlinedTextField(
                    value = uiState.status,
                    onValueChange = {},
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    readOnly = true,
                    label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) }
                )
                ExposedDropdownMenu(
                    expanded = statusExpanded,
                    onDismissRequest = { statusExpanded = false }
                ) {
                    sessionStatusOptions.forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status) },
                            onClick = {
                                onStatusChanged(status)
                                statusExpanded = false
                            }
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = uiState.isPaid,
                    onCheckedChange = onPaidChanged
                )
                Text("Pago")
            }
            OutlinedTextField(
                value = uiState.notes,
                onValueChange = onNotesChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Observações") },
                minLines = 2
            )
            Button(
                onClick = onSaveSession,
                enabled = uiState.selectedPatient != null
            ) {
                Text(if (uiState.editingSession == null) "Salvar sessão" else "Atualizar sessão")
            }
        }
    }
}

@Composable
private fun SessionRow(
    session: TherapySession,
    patientName: String,
    onEditSession: (TherapySession) -> Unit,
    onDeleteSession: (TherapySession) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = patientName.ifBlank { "Paciente" },
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "${dateFormat.format(session.date)} as ${formatTime(session.startMinute)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${session.durationMinutes} min - ${formatPrice(session.priceInCents)} - ${session.status} - ${session.paymentStatus}",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onEditSession(session) }) {
                    Text("Editar")
                }
                TextButton(onClick = { onDeleteSession(session) }) {
                    Text("Excluir")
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

private fun formatPrice(priceInCents: Long): String {
    return "R$ %.2f".format(Locale("pt", "BR"), priceInCents / 100.0)
}

private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))

private val sessionStatusOptions = listOf(
    SessionStatus.SCHEDULED,
    "Confirmada",
    SessionStatus.COMPLETED,
    SessionStatus.CANCELED,
    "Faltou"
)
