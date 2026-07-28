package com.example.therapyflow.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.therapyflow.R

@Composable
fun TherapyFlowLogo(
    modifier: Modifier = Modifier,
    contentDescription: String = "TherapyFlow",
    horizontal: Boolean = true
) {
    Image(
        painter = painterResource(
            id = if (horizontal) {
                R.drawable.therapyflow_logo_horizontal
            } else {
                R.drawable.therapyflow_icon
            }
        ),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Composable
fun EmptyStateText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun DashboardContentScaffold(
    title: String,
    subtitle: String,
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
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
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ScrollableTabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { onTabSelected(index) },
                        text = { Text(label) }
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                content()
            }
        }
    }
}

@Composable
fun <T> SelectorCard(
    title: String,
    emptyText: String,
    selectedText: String?,
    items: List<T>,
    itemLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = selectedText ?: emptyText, style = MaterialTheme.typography.bodyMedium)
            items.forEach { item ->
                FilterChip(
                    selected = itemLabel(item) == selectedText,
                    onClick = { onSelect(item) },
                    label = { Text(itemLabel(item)) }
                )
            }
        }
    }
}

@Composable
fun MaskedOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null
) {
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(value, selection = TextRange(value.length)))
    }

    LaunchedEffect(value) {
        if (value != fieldValue.text) {
            fieldValue = TextFieldValue(value, selection = TextRange(value.length))
        }
    }

    OutlinedTextField(
        value = fieldValue,
        onValueChange = { newValue ->
            fieldValue = newValue.copy(selection = TextRange(newValue.text.length))
            onValueChange(newValue.text)
        },
        modifier = modifier,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}

@Composable
fun PhoneOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null
) {
    val formattedValue = formatPhone(value)
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(formattedValue, selection = TextRange(formattedValue.length)))
    }

    LaunchedEffect(value) {
        val nextText = formatPhone(value)
        if (nextText != fieldValue.text) {
            fieldValue = TextFieldValue(nextText, selection = TextRange(nextText.length))
        }
    }

    OutlinedTextField(
        value = fieldValue,
        onValueChange = { newValue ->
            val digitsBeforeCursor = newValue.text
                .take(newValue.selection.end)
                .count { it.isDigit() }
            val digits = normalizePhone(newValue.text)
            val formatted = formatPhone(digits)
            val cursor = cursorOffsetForDigitCount(formatted, digitsBeforeCursor.coerceAtMost(digits.length))

            fieldValue = TextFieldValue(formatted, selection = TextRange(cursor))
            onValueChange(digits)
        },
        modifier = modifier,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
    )
}

private fun cursorOffsetForDigitCount(value: String, digitCount: Int): Int {
    if (digitCount <= 0) return value.indexOfFirst { it.isDigit() }.coerceAtLeast(0)

    var seenDigits = 0
    value.forEachIndexed { index, char ->
        if (char.isDigit()) {
            seenDigits++
            if (seenDigits == digitCount) {
                return index + 1
            }
        }
    }

    return value.length
}
