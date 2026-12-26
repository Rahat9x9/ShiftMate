package com.rahatgul.shiftmate.ui.incident

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rahatgul.shiftmate.domain.StructuredIncident

/**
 * Preview of the auto-structured report. The officer sees exactly what
 * will be submitted, the classifier's confidence, and can edit before
 * sending — automation assists, the officer stays responsible.
 */
@Composable
fun IncidentSummaryPreview(structured: StructuredIncident) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Structured report (review before sending)",
                style = MaterialTheme.typography.titleMedium
            )
            Text("Type: ${structured.type} · Severity: ${structured.severity}")
            Text(
                "Classification confidence: " +
                    "${(structured.confidence * 100).toInt()}% — " +
                    "please check type and severity."
            )
            Text("What happened", style = MaterialTheme.typography.titleSmall)
            Text(structured.summary)
            Text("Action taken", style = MaterialTheme.typography.titleSmall)
            Text(structured.actionTaken)
            Text("Follow-up", style = MaterialTheme.typography.titleSmall)
            Text(structured.followUp)
        }
    }
}
