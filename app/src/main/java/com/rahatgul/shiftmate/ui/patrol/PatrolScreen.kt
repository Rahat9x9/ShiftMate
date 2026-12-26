package com.rahatgul.shiftmate.ui.patrol

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Patrol checkpoints screen. In the full build the "Scan QR" button
 * opens a CameraX preview with ML Kit barcode scanning, and NFC tags
 * are read via NfcAdapter — both call viewModel.onCodeScanned().
 * Manual code entry is the fallback for a damaged code/tag, so a
 * patrol is never impossible to record.
 */
@Composable
fun PatrolScreen(
    onScanQrClick: () -> Unit = {},
    viewModel: PatrolViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val timeFmt = SimpleDateFormat("HH:mm", Locale.UK)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Patrol Checkpoints", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Scan each checkpoint QR code (or tap the NFC tag) to prove " +
                "the patrol. Works offline; missed patrols alert your manager."
        )

        Button(onClick = onScanQrClick, modifier = Modifier.fillMaxWidth()) {
            Text("Scan QR checkpoint")
        }

        OutlinedTextField(
            value = state.manualCode,
            onValueChange = viewModel::onManualCodeChange,
            label = { Text("Or type checkpoint code") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Button(
            onClick = viewModel::submitManualCode,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Record patrol") }

        state.message?.let { Text(it) }
        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Text("Checkpoints on this site", style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.checkpoints) { cp ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(cp.label, style = MaterialTheme.typography.titleSmall)
                        Text("Every ${cp.intervalMinutes} min · ${cp.siteName}")
                    }
                }
            }
            items(state.recentScans) { scan ->
                Text(
                    "✓ ${scan.checkpointLabel} — " +
                        timeFmt.format(Date(scan.scannedAt)) +
                        if (scan.syncPending) " (waiting for signal)" else ""
                )
            }
        }
    }
}
