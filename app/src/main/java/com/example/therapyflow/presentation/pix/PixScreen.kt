package com.example.therapyflow.presentation.pix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp

@Composable
fun PixScreen(
    viewModel: PixViewModel,
    editable: Boolean,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "PIX",
            style = MaterialTheme.typography.titleLarge
        )

        if (editable) {
            OutlinedTextField(
                value = uiState.pixKey,
                onValueChange = viewModel::onPixKeyChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Chave PIX") },
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.defaultAmount,
                onValueChange = viewModel::onDefaultAmountChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Valor padrão da sessão") },
                singleLine = true
            )
            Button(onClick = viewModel::saveSettings) {
                Text("Salvar")
            }
        }

        PixCopyPasteCard(
            copyPaste = uiState.copyPaste,
            onCopy = {
                clipboardManager.setText(AnnotatedString(uiState.copyPaste))
            }
        )

        uiState.errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        uiState.successMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun PixCopyPasteCard(
    copyPaste: String,
    onCopy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "PIX Copia e Cola",
                style = MaterialTheme.typography.titleMedium
            )
            if (copyPaste.isBlank()) {
                Text(
                    text = "Configure a chave PIX e o valor padrão para gerar o código.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                SelectionContainer {
                    Text(
                        text = copyPaste,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(onClick = onCopy) {
                        Text("Copiar")
                    }
                }
            }
        }
    }
}
