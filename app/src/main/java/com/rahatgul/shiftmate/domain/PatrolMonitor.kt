package com.rahatgul.shiftmate.domain

import com.rahatgul.shiftmate.data.model.PatrolCheckpoint
import com.rahatgul.shiftmate.data.model.PatrolScan
import com.rahatgul.shiftmate.data.model.PatrolStatus

/**
 * Decides whether a checkpoint patrol is due, done or missed.
 * Pure logic, unit-tested in PatrolMonitorTest.
 */
object PatrolMonitor {

    fun statusFor(
        checkpoint: PatrolCheckpoint,
        lastScan: PatrolScan?,
        shiftStart: Long,
        now: Long
    ): PatrolStatus {
        val intervalMs = checkpoint.intervalMinutes * 60_000L
        val graceMs = checkpoint.graceMinutes * 60_000L
        // First patrol is due one interval after the shift starts;
        // after that, one interval after the previous scan.
        val nextDue = (lastScan?.scannedAt ?: shiftStart) + intervalMs
        return when {
            now <= nextDue -> PatrolStatus.DUE
            now <= nextDue + graceMs -> PatrolStatus.DUE // in grace period
            else -> PatrolStatus.MISSED
        }
    }

    /** Parses "shiftmate://checkpoint/cp-014" (QR) or a typed code. */
    fun parseCheckpointCode(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("shiftmate://checkpoint/") ->
                trimmed.removePrefix("shiftmate://checkpoint/")
                    .takeIf { it.isNotBlank() }
            trimmed.matches(Regex("[A-Za-z0-9\\-]{3,32}")) -> trimmed
            else -> null
        }
    }
}
