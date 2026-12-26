package com.rahatgul.shiftmate.ui.checkin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * One-tap check-in/out. Replaces "on site" group-chat messages with a
 * timestamped (and, with permission, located) record that managers,
 * payroll and clients can rely on.
 */
@Composable
fun CheckInScreen(
    isCheckOut: Boolean,
    onDone: () -> Unit,
    viewModel: CheckInViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            if (isCheckOut) "Check out" else "Check in",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            if (isCheckOut)
                "Confirm you are leaving site. Your finish time will be recorded."
            else
                "Confirm you have arrived on site. Your start time " +
                    "(and location, if you allow it) will be recorded."
        )

        state.message?.let { Text(it) }

        if (!state.done) {
            Button(
                onClick = {
                    if (isCheckOut) viewModel.confirmCheckOut()
                    else viewModel.confirmCheckIn()
                },
                enabled = !state.isWorking,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isWorking) CircularProgressIndicator()
                else Text(if (isCheckOut) "Confirm check-out" else "Confirm check-in")
            }
        } else {
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text("Back to dashboard")
            }
        }
    }
}
