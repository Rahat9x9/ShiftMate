package com.rahatgul.shiftmate.ui.shifts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rahatgul.shiftmate.ui.dashboard.ShiftSummaryCard

/**
 * Full rota for the signed-in officer. Replaces rota screenshots in a
 * group chat: always current, and available offline from the Room cache.
 */
@Composable
fun ShiftsScreen(viewModel: ShiftsViewModel = hiltViewModel()) {
    val shifts by viewModel.shifts.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("My shifts", style = MaterialTheme.typography.headlineMedium)
        if (shifts.isEmpty()) {
            Text(
                "No shifts yet. When your manager publishes your rota, " +
                    "it will appear here automatically."
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 16.dp)
            ) {
                items(shifts, key = { it.id }) { shift ->
                    ShiftSummaryCard(shift)
                }
            }
        }
    }
}
