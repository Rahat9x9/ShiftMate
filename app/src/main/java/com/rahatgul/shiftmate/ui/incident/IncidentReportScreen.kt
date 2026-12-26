package com.rahatgul.shiftmate.ui.incident

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rahatgul.shiftmate.data.model.IncidentType
import com.rahatgul.shiftmate.data.model.Severity

/**
 * Structured incident report: type, severity, description, photo.
 * Designed to be completed in under a minute on site, and to work
 * offline — the report is saved on the phone and syncs later.
 * (Photo capture uses the camera intent; the returned file path is
 * passed to viewModel.onPhotoAttached.)
 */
@Composable
fun IncidentReportScreen(
    onTakePhotoClick: () -> Unit,
    onDone: () -> Unit,
    viewModel: IncidentViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    if (state.submitted) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Report submitted", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Your incident report is saved and will reach your manager " +
                    "as soon as you have signal."
            )
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text("Back to dashboard")
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Report an incident", style = MaterialTheme.typography.headlineMedium)

        Text("Type", style = MaterialTheme.typography.titleMedium)
        IncidentType.entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { type ->
                    FilterChip(
                        selected = state.type == type,
                        onClick = { viewModel.onTypeChange(type) },
                        label = { Text(type.name.replace('_', ' ')) }
                    )
                }
            }
        }

        Text("Severity", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Severity.entries.forEach { severity ->
                FilterChip(
                    selected = state.severity == severity,
                    onClick = { viewModel.onSeverityChange(severity) },
                    label = { Text(severity.name) }
                )
            }
        }

        OutlinedTextField(
            value = state.description,
            onValueChange = viewModel::onDescriptionChange,
            label = { Text("What happened?") },
            placeholder = { Text("Who, what, where, when…") },
            modifier = Modifier.fillMaxWidth().height(140.dp)
        )

        OutlinedButton(onClick = onTakePhotoClick, modifier = Modifier.fillMaxWidth()) {
            Text(
                if (state.localPhotoPath == null) "Attach a photo"
                else "Photo attached ✓ (tap to retake)"
            )
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = viewModel::submit,
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSubmitting) CircularProgressIndicator()
            else Text("Submit report")
        }
    }
}
