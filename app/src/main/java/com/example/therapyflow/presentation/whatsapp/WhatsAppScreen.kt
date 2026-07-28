package com.example.therapyflow.presentation.whatsapp

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.WhatsAppSchedule
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.usecase.WhatsAppMessageDraft
import com.example.therapyflow.domain.util.formatBrazilianPhone
import com.example.therapyflow.ui.components.MaskedOutlinedTextField
import com.example.therapyflow.ui.components.PhoneOutlinedTextField
import com.example.therapyflow.ui.components.whatsappPhone
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun WhatsAppScreen(
    viewModel: WhatsAppViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "WhatsApp",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            SelectorSection(
                workspaces = uiState.workspaces,
                selectedWorkspace = uiState.selectedWorkspace,
                onWorkspaceSelected = viewModel::selectWorkspace,
                psychologists = uiState.psychologists,
                selectedPsychologist = uiState.selectedPsychologist,
                onPsychologistSelected = viewModel::selectPsychologist,
                patients = uiState.patients,
                selectedPatient = uiState.selectedPatient,
                onPatientSelected = viewModel::selectPatient
            )
        }

        item {
            IndividualMessageSection(
                patientName = uiState.manualPatientName,
                phone = uiState.manualPhone,
                message = uiState.individualMessage,
                draft = uiState.individualDraft,
                onPatientNameChanged = viewModel::onManualPatientNameChanged,
                onPhoneChanged = viewModel::onManualPhoneChanged,
                onMessageChanged = viewModel::onIndividualMessageChanged,
                onSend = { draft -> openWhatsApp(context, draft.phone, draft.message) }
            )
        }

        item {
            DraftListSection(
                title = "Atendimentos do dia",
                emptyText = "Nenhum atendimento de hoje com telefone cadastrado.",
                drafts = uiState.todayDrafts,
                onSend = { draft -> openWhatsApp(context, draft.phone, draft.message) }
            )
        }

        item {
            ScheduleSection(
                date = uiState.scheduleDate,
                message = uiState.scheduleMessage,
                recurrence = uiState.recurrence,
                onDateChanged = viewModel::onScheduleDateChanged,
                onMessageChanged = viewModel::onScheduleMessageChanged,
                onRecurrenceChanged = viewModel::onRecurrenceChanged,
                onSave = viewModel::saveSchedule
            )
        }

        if (uiState.schedules.isEmpty()) {
            item { EmptyText("Nenhuma mensagem agendada.") }
        } else {
            items(uiState.schedules) { schedule ->
                ScheduleRow(
                    schedule = schedule,
                    onSend = { openWhatsApp(context, schedule.phone, schedule.message) },
                    onDelete = { viewModel.deleteSchedule(schedule) }
                )
            }
        }

        item {
            ChargeSection(
                chargeAfterDays = uiState.chargeAfterDays,
                onChargeAfterDaysChanged = viewModel::onChargeAfterDaysChanged,
                drafts = uiState.chargeDrafts,
                onSend = { draft -> openWhatsApp(context, draft.phone, draft.message) }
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

        uiState.successMessage?.let { message ->
            item {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun SelectorSection(
    workspaces: List<Workspace>,
    selectedWorkspace: Workspace?,
    onWorkspaceSelected: (Workspace) -> Unit,
    psychologists: List<Psychologist>,
    selectedPsychologist: Psychologist?,
    onPsychologistSelected: (Psychologist) -> Unit,
    patients: List<Patient>,
    selectedPatient: Patient?,
    onPatientSelected: (Patient) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Contexto", style = MaterialTheme.typography.titleMedium)
            ChipRow(
                values = workspaces,
                selected = selectedWorkspace,
                label = { it.name },
                onSelected = onWorkspaceSelected
            )
            ChipRow(
                values = psychologists,
                selected = selectedPsychologist,
                label = { it.name },
                onSelected = onPsychologistSelected
            )
            ChipRow(
                values = patients,
                selected = selectedPatient,
                label = { it.name },
                onSelected = onPatientSelected
            )
        }
    }
}

@Composable
private fun IndividualMessageSection(
    patientName: String,
    phone: String,
    message: String,
    draft: WhatsAppMessageDraft?,
    onPatientNameChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onMessageChanged: (String) -> Unit,
    onSend: (WhatsAppMessageDraft) -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Mensagem individual", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = patientName,
                onValueChange = onPatientNameChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Paciente") },
                singleLine = true
            )
            PhoneOutlinedTextField(
                value = phone,
                onValueChange = onPhoneChanged,
                modifier = Modifier.fillMaxWidth(),
                label = "Telefone",
                placeholder = "(00) 00000-0000"
            )
            OutlinedTextField(
                value = message,
                onValueChange = onMessageChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Mensagem") },
                minLines = 3
            )
            Button(
                onClick = { draft?.let(onSend) },
                enabled = draft != null
            ) {
                Text("Abrir WhatsApp")
            }
        }
    }
}

@Composable
private fun ScheduleSection(
    date: String,
    message: String,
    recurrence: String,
    onDateChanged: (String) -> Unit,
    onMessageChanged: (String) -> Unit,
    onRecurrenceChanged: (String) -> Unit,
    onSave: () -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Agendamento", style = MaterialTheme.typography.titleMedium)
            MaskedOutlinedTextField(
                value = date,
                onValueChange = onDateChanged,
                modifier = Modifier.fillMaxWidth(),
                label = "Data de envio",
                placeholder = "dd/MM/aaaa"
            )
            OutlinedTextField(
                value = message,
                onValueChange = onMessageChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Mensagem agendada") },
                minLines = 3
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WhatsAppViewModel.recurrences) { option ->
                    FilterChip(
                        selected = recurrence == option,
                        onClick = { onRecurrenceChanged(option) },
                        label = { Text(option) }
                    )
                }
            }
            Button(onClick = onSave) {
                Text("Salvar agendamento")
            }
        }
    }
}

@Composable
private fun DraftListSection(
    title: String,
    emptyText: String,
    drafts: List<WhatsAppMessageDraft>,
    onSend: (WhatsAppMessageDraft) -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            if (drafts.isEmpty()) {
                EmptyText(emptyText)
            } else {
                drafts.forEach { draft ->
                    DraftRow(draft = draft, onSend = { onSend(draft) })
                }
            }
        }
    }
}

@Composable
private fun ChargeSection(
    chargeAfterDays: String,
    onChargeAfterDaysChanged: (String) -> Unit,
    drafts: List<WhatsAppMessageDraft>,
    onSend: (WhatsAppMessageDraft) -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Cobrança após atraso", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = chargeAfterDays,
                onValueChange = onChargeAfterDaysChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Enviar após X dias") },
                singleLine = true
            )
            if (drafts.isEmpty()) {
                EmptyText("Nenhuma cobrança pendente neste critério.")
            } else {
                drafts.forEach { draft ->
                    DraftRow(draft = draft, onSend = { onSend(draft) })
                }
            }
        }
    }
}

@Composable
private fun DraftRow(
    draft: WhatsAppMessageDraft,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = draft.title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = draft.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onSend) {
            Text("Enviar")
        }
    }
}

@Composable
private fun ScheduleRow(
    schedule: WhatsAppSchedule,
    onSend: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = schedule.patientName, style = MaterialTheme.typography.titleSmall)
            Text(
                text = formatBrazilianPhone(schedule.phone).ifBlank { "Telefone não informado" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${dateFormat.format(schedule.scheduledDate)} - ${schedule.recurrence}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = schedule.message, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSend) {
                    Text("Abrir WhatsApp")
                }
                TextButton(onClick = onDelete) {
                    Text("Remover")
                }
            }
        }
    }
}

@Composable
private fun <T> ChipRow(
    values: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelected: (T) -> Unit
) {
    if (values.isEmpty()) {
        EmptyText("Nenhum item cadastrado.")
        return
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(values) { value ->
            FilterChip(
                selected = value == selected,
                onClick = { onSelected(value) },
                label = { Text(label(value)) }
            )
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

private fun openWhatsApp(context: Context, phone: String, message: String) {
    val encodedMessage = URLEncoder.encode(message, "UTF-8")
    val uri = Uri.parse("https://wa.me/${whatsappPhone(phone)}?text=$encodedMessage")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    context.startActivity(intent)
}

private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
