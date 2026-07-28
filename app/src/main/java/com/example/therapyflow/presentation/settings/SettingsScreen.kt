package com.example.therapyflow.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.therapyflow.ui.components.MaskedOutlinedTextField

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Configurações", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Preferências do app, sessões e backup local.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            ThemeCard(
                darkTheme = uiState.darkTheme,
                onDarkThemeChanged = viewModel::onDarkThemeChanged
            )
        }

        item {
            DefaultsCard(
                defaultDuration = uiState.defaultDuration,
                defaultValue = uiState.defaultValue,
                preferences = uiState.preferences,
                onDefaultDurationChanged = viewModel::onDefaultDurationChanged,
                onDefaultValueChanged = viewModel::onDefaultValueChanged,
                onPreferencesChanged = viewModel::onPreferencesChanged,
                onSave = viewModel::saveSettings
            )
        }

        item {
            BackupCard(
                lastBackupPath = uiState.lastBackupPath,
                onCreateBackup = viewModel::createBackup,
                onRestoreBackup = viewModel::restoreBackup
            )
        }

        uiState.message?.let { message ->
            item {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        uiState.errorMessage?.let { message ->
            item {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun ThemeCard(
    darkTheme: Boolean,
    onDarkThemeChanged: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Tema escuro", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (darkTheme) "Ativo" else "Tema claro",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = darkTheme,
                onCheckedChange = onDarkThemeChanged
            )
        }
    }
}

@Composable
private fun DefaultsCard(
    defaultDuration: String,
    defaultValue: String,
    preferences: String,
    onDefaultDurationChanged: (String) -> Unit,
    onDefaultValueChanged: (String) -> Unit,
    onPreferencesChanged: (String) -> Unit,
    onSave: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Padrões", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = defaultDuration,
                onValueChange = onDefaultDurationChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tempo padrão das sessões") },
                singleLine = true
            )
            MaskedOutlinedTextField(
                value = defaultValue,
                onValueChange = onDefaultValueChanged,
                modifier = Modifier.fillMaxWidth(),
                label = "Valor padrão"
            )
            OutlinedTextField(
                value = preferences,
                onValueChange = onPreferencesChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Preferências") },
                minLines = 3
            )
            Button(onClick = onSave) {
                Text("Salvar configurações")
            }
        }
    }
}

@Composable
private fun BackupCard(
    lastBackupPath: String?,
    onCreateBackup: () -> Unit,
    onRestoreBackup: () -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Backup", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onCreateBackup,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Criar backup")
                }
                TextButton(
                    onClick = onRestoreBackup,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Restaurar")
                }
            }
            lastBackupPath?.let { path ->
                Text(
                    text = path,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
