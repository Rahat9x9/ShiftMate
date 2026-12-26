package com.rahatgul.shiftmate.ui.safety

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * Lone-worker safety screen. Designed for stress: one huge SOS button,
 * one clear "I'm OK" button, nothing else to figure out at 3am.
 */
@Composable
fun SafetyScreen(
    viewModel: SafetyViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Lone Worker Safety", style = MaterialTheme.typography.headlineMedium)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                val mins = state.minutesUntilDue
                Text(
                    when {
                        mins == null -> "No welfare check scheduled."
                        mins > 0 -> "Next welfare check in $mins minutes."
                        else -> "Welfare check due now — please confirm you are OK."
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "If a check is missed, your manager is alerted " +
                        "automatically with your last known location."
                )
            }
        }

        Button(
            onClick = { viewModel.confirmOk(null, null) },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            enabled = state.nextCheck != null
        ) { Text("I'm OK") }

        // SOS: deliberately huge and red. Location is attached by the
        // ViewModel flow in the full build (Fused Location, as check-in).
        Button(
            onClick = { viewModel.pressSos(null, null) },
            modifier = Modifier.size(180.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
        ) {
            Text("SOS", style = MaterialTheme.typography.headlineLarge)
        }
        Text("Press SOS in an emergency. Works offline — sends when signal returns.")

        state.message?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
    }
}
