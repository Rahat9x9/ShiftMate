package com.rahatgul.shiftmate

import com.rahatgul.shiftmate.data.model.IncidentType
import com.rahatgul.shiftmate.data.model.PatrolCheckpoint
import com.rahatgul.shiftmate.data.model.PatrolStatus
import com.rahatgul.shiftmate.data.model.Severity
import com.rahatgul.shiftmate.domain.OnDeviceIncidentSummaryEngine
import com.rahatgul.shiftmate.domain.PatrolMonitor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PatrolAndSummaryTest {

    @Test fun `patrol is missed after interval plus grace`() {
        val cp = PatrolCheckpoint(
            id = "cp1", label = "Car Park B",
            intervalMinutes = 60, graceMinutes = 15
        )
        val start = 0L
        assertEquals(
            PatrolStatus.DUE,
            PatrolMonitor.statusFor(cp, null, start, now = 30 * 60_000L)
        )
        assertEquals(
            PatrolStatus.MISSED,
            PatrolMonitor.statusFor(cp, null, start, now = 76 * 60_000L)
        )
    }

    @Test fun `checkpoint codes parse from QR payload and typed code`() {
        assertEquals("cp-014", PatrolMonitor.parseCheckpointCode("shiftmate://checkpoint/cp-014"))
        assertEquals("cp-014", PatrolMonitor.parseCheckpointCode(" cp-014 "))
        assertNull(PatrolMonitor.parseCheckpointCode("https://example.com/x"))
    }

    @Test fun `rough notes become a structured report without inventing facts`() =
        runBlocking {
            val result = OnDeviceIncidentSummaryEngine().structure(
                roughNotes = "Man collapsed near reception, bleeding from head. " +
                    "I gave first aid and called an ambulance.",
                siteName = "Mercure Holland House Hotel"
            )
            assertEquals(IncidentType.MEDICAL, result.type)
            assertEquals(Severity.HIGH, result.severity)
            assertTrue(result.actionTaken.contains("first aid", ignoreCase = true))
            assertTrue(result.summary.contains("collapsed", ignoreCase = true))
            assertTrue(result.confidence > 0.5)
        }
}
