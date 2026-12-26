package com.rahatgul.shiftmate.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rahatgul.shiftmate.data.model.Shift
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Officer home screen: answers the two questions a guard has at the
 * start of a shift — "where am I working?" and "how do I check in?" —
 * plus a one-tap route to reporting an incident.
 */
@Composable
fun DashboardScreen(
    onCheckInClick: (shiftId: String) -> Unit,
    onReportIncidentClick: (shiftId: String) -> Unit,
    onViewAllShiftsClick: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Hello, ${state.officerName}",
            style = MaterialTheme.typography.headlineMedium
        )

        if (state.isLoading) {
            CircularProgressIndicator()
            return@Column
        }

        val activeShift = state.currentShift ?: state.nextShift
        if (activeShift == null) {
            Text("No upcoming shifts. Your manager will publish your rota here.")
        } else {
            ShiftSummaryCard(activeShift)
            if (state.currentShift == null) {
                Button(
                    onClick = { onCheckInClick(activeShift.id) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Check in to this shift") }
            } else {
                Button(
                    onClick = { onCheckInClick(activeShift.id) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Check out") }
                OutlinedButton(
                    onClick = { onReportIncidentClick(activeShift.id) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Report an incident") }
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onViewAllShiftsClick,
            modifier = Modifier.fillMaxWidth()
        ) { Text("View all my shifts") }
    }
}

@Composable
fun ShiftSummaryCard(shift: Shift) {
    val timeFormat = SimpleDateFormat("EEE d MMM, HH:mm", Locale.UK)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(shift.siteName, style = MaterialTheme.typography.titleLarge)
            Text(shift.siteAddress, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "${timeFormat.format(Date(shift.startTime))} – " +
                    SimpleDateFormat("HH:mm", Locale.UK).format(Date(shift.endTime))
            )
            Text("Status: ${shift.status.name.replace('_', ' ')}")
            if (shift.syncPending) {
                Text(
                    "Saved on this phone — will sync when you have signal.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
