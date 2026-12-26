package com.rahatgul.shiftmate.data.repository

import com.rahatgul.shiftmate.data.local.SafetyDao
import com.rahatgul.shiftmate.data.model.AlertType
import com.rahatgul.shiftmate.data.model.SafetyAlert
import com.rahatgul.shiftmate.data.model.WelfareCheck
import com.rahatgul.shiftmate.data.model.WelfareStatus
import com.rahatgul.shiftmate.domain.LoneWorkerMonitor
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lone-worker safety repository. Same offline-first rule as the rest of
 * ShiftMate: record locally first, sync when possible. An SOS pressed
 * in a basement with no signal is still recorded with time + location
 * and is sent the moment connectivity returns — and the officer is
 * told honestly whether it has been delivered yet.
 */
@Singleton
class SafetyRepository @Inject constructor(
    private val safetyDao: SafetyDao
    // Integration point: inject FirebaseDataSource to push alerts to
    // Firestore and trigger FCM to managers (Cloud Function on
    // safety_alerts/{id} create). Kept behind the repository so the
    // UI and logic do not change when that is wired up.
) {
    fun observeChecks(shiftId: String): Flow<List<WelfareCheck>> =
        safetyDao.observeChecks(shiftId)

    fun observeAlerts(): Flow<List<SafetyAlert>> = safetyDao.observeAlerts()

    /** Called at check-in: creates the welfare schedule for the shift. */
    suspend fun startLoneWorkerSchedule(
        officerId: String, shiftId: String, shiftStart: Long, shiftEnd: Long
    ) {
        LoneWorkerMonitor.scheduleForShift(officerId, shiftId, shiftStart, shiftEnd)
            .forEach { safetyDao.insertCheck(it) }
    }

    /** Officer taps "I'm OK". Stores fresh location with the confirm. */
    suspend fun confirmOk(check: WelfareCheck, lat: Double?, lng: Double?) {
        safetyDao.updateCheck(
            check.copy(
                status = WelfareStatus.CONFIRMED_OK,
                confirmedAt = System.currentTimeMillis(),
                lastLat = lat ?: check.lastLat,
                lastLng = lng ?: check.lastLng,
                lastLocationAt = System.currentTimeMillis(),
                syncPending = true
            )
        )
    }

    /**
     * Run periodically (WorkManager, every 5 min during a shift).
     * Any check past its grace period becomes a manager alert carrying
     * the officer's last known location.
     */
    suspend fun escalateOverdueChecks(
        officerName: String,
        siteName: String,
        now: Long = System.currentTimeMillis()
    ): List<SafetyAlert> {
        val raised = mutableListOf<SafetyAlert>()
        safetyDao.overdueChecks(now = now).forEach { check ->
            if (LoneWorkerMonitor.decide(check, now) ==
                LoneWorkerMonitor.Decision.ESCALATE_TO_MANAGER
            ) {
                safetyDao.updateCheck(
                    check.copy(status = WelfareStatus.ESCALATED, syncPending = true)
                )
                val alert = SafetyAlert(
                    id = UUID.randomUUID().toString(),
                    officerId = check.officerId,
                    officerName = officerName,
                    shiftId = check.shiftId,
                    siteName = siteName,
                    type = AlertType.MISSED_WELFARE_CHECK,
                    message = "Missed welfare check due at ${check.dueAt}. " +
                        "Last known location attached.",
                    lat = check.lastLat,
                    lng = check.lastLng
                )
                safetyDao.insertAlert(alert)
                raised += alert
            }
        }
        return raised
    }

    /** SOS panic button: one press, no menus, works offline. */
    suspend fun raiseSos(
        officerId: String,
        officerName: String,
        shiftId: String,
        siteName: String,
        lat: Double?,
        lng: Double?
    ): SafetyAlert {
        val alert = SafetyAlert(
            id = UUID.randomUUID().toString(),
            officerId = officerId,
            officerName = officerName,
            shiftId = shiftId,
            siteName = siteName,
            type = AlertType.SOS_PANIC,
            message = "SOS pressed by $officerName at $siteName.",
            lat = lat,
            lng = lng
        )
        safetyDao.insertAlert(alert)
        return alert
    }
}
