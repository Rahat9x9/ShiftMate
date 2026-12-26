package com.rahatgul.shiftmate.ui.manager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rahatgul.shiftmate.data.model.Incident
import com.rahatgul.shiftmate.data.model.Shift
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Manager home screen: who is on site right now, today's shifts, and
 * the latest incident reports — live, without chasing chat messages.
 */
@Composable
fun ManagerScreen(viewModel: ManagerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Manager overview", style = MaterialTheme.typography.headlineMedium)

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
            return@Column
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(top = 16.dp)
        ) {
            item {
                Text(
                    "On site now (${state.onSiteNow.size})",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            if (state.onSiteNow.isEmpty()) {
                item { Text("Nobody is checked in at the moment.") }
            }
            items(state.onSiteNow, key = { "on-${it.id}" }) { shift ->
                OnSiteRow(shift)
            }

            item {
                Text(
                    "Today's shifts (${state.todaysShifts.size})",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items(state.todaysShifts, key = { "today-${it.id}" }) { shift ->
                OnSiteRow(shift)
            }

            item {
                Text(
                    "Latest incidents",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            if (state.latestIncidents.isEmpty()) {
                item { Text("No incidents reported.") }
            }
            items(state.latestIncidents, key = { "inc-${it.id}" }) { incident ->
                IncidentRow(incident)
            }
        }
    }
}

@Composable
private fun OnSiteRow(shift: Shift) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.UK)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "${shift.officerName} — ${shift.siteName}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "${timeFormat.format(Date(shift.startTime))}–" +
                    "${timeFormat.format(Date(shift.endTime))} · " +
                    shift.status.name.replace('_', ' ')
            )
            shift.checkInTime?.let {
                Text("Checked in at ${timeFormat.format(Date(it))}")
            }
        }
    }
}

@Composable
private fun IncidentRow(incident: Incident) {
    val format = SimpleDateFormat("EEE d MMM HH:mm", Locale.UK)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "${incident.type.name.replace('_', ' ')} · ${incident.severity.name}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(incident.description, maxLines = 3)
            Text(
                "${incident.officerName} · ${incident.siteName} · " +
                    format.format(Date(incident.createdAt)),
                style = MaterialTheme.typography.bodySmall
            )
            if (incident.photoUrl != null) {
                Text("Photo attached", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
