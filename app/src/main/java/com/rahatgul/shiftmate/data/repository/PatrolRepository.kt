package com.rahatgul.shiftmate.data.repository

import com.rahatgul.shiftmate.data.local.PatrolDao
import com.rahatgul.shiftmate.data.model.AlertType
import com.rahatgul.shiftmate.data.model.PatrolCheckpoint
import com.rahatgul.shiftmate.data.model.PatrolScan
import com.rahatgul.shiftmate.data.model.PatrolStatus
import com.rahatgul.shiftmate.data.model.SafetyAlert
import com.rahatgul.shiftmate.data.model.ScanMethod
import com.rahatgul.shiftmate.data.local.SafetyDao
import com.rahatgul.shiftmate.domain.PatrolMonitor
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Patrol checkpoints: QR/NFC scans are proof of presence. Scans save
 * locally with the real scan timestamp (offline-safe) and sync later;
 * a checkpoint not visited within its interval + grace raises a
 * missed-patrol alert for the manager.
 */
@Singleton
class PatrolRepository @Inject constructor(
    private val patrolDao: PatrolDao,
    private val safetyDao: SafetyDao
) {
    fun observeCheckpoints(site: String): Flow<List<PatrolCheckpoint>> =
        patrolDao.observeCheckpoints(site)

    fun observeScans(shiftId: String): Flow<List<PatrolScan>> =
        patrolDao.observeScans(shiftId)

    /**
     * Records a scan from a raw QR payload, NFC tag or typed code.
     * Returns the checkpoint, or null if the code is not recognised —
     * the UI then tells the officer instead of silently failing.
     */
    suspend fun recordScan(
        rawCode: String,
        method: ScanMethod,
        officerId: String,
        shiftId: String,
        lat: Double?,
        lng: Double?
    ): PatrolCheckpoint? {
        val code = PatrolMonitor.parseCheckpointCode(rawCode) ?: return null
        val checkpoint = patrolDao.checkpointByCode(code)
            ?: patrolDao.checkpointByCode("shiftmate://checkpoint/$code")
            ?: return null
        patrolDao.insertScan(
            PatrolScan(
                id = UUID.randomUUID().toString(),
                checkpointId = checkpoint.id,
                checkpointLabel = checkpoint.label,
                officerId = officerId,
                shiftId = shiftId,
                method = method,
                lat = lat,
                lng = lng
            )
        )
        return checkpoint
    }

    /** Raises an alert for every checkpoint whose patrol is missed. */
    suspend fun checkMissedPatrols(
        checkpoints: List<PatrolCheckpoint>,
        officerId: String,
        officerName: String,
        shiftId: String,
        shiftStart: Long,
        now: Long = System.currentTimeMillis()
    ): List<SafetyAlert> {
        val raised = mutableListOf<SafetyAlert>()
        checkpoints.forEach { cp ->
            val last = patrolDao.lastScan(cp.id)
            if (PatrolMonitor.statusFor(cp, last, shiftStart, now) ==
                PatrolStatus.MISSED
            ) {
                val alert = SafetyAlert(
                    id = UUID.randomUUID().toString(),
                    officerId = officerId,
                    officerName = officerName,
                    shiftId = shiftId,
                    siteName = cp.siteName,
                    type = AlertType.MISSED_PATROL,
                    message = "Patrol missed: ${cp.label} " +
                        "(every ${cp.intervalMinutes} min).",
                    lat = last?.lat,
                    lng = last?.lng
                )
                safetyDao.insertAlert(alert)
                raised += alert
            }
        }
        return raised
    }
}
