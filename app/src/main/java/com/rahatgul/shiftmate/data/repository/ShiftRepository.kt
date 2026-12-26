package com.rahatgul.shiftmate.data.repository

import com.rahatgul.shiftmate.data.local.ShiftDao
import com.rahatgul.shiftmate.data.model.Shift
import com.rahatgul.shiftmate.data.model.ShiftStatus
import com.rahatgul.shiftmate.data.remote.FirebaseDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for shifts.
 *
 * Reads come from Room (instant, offline-safe). A Firestore listener
 * keeps Room updated in real time. Writes go to Room first with
 * syncPending = true, then upload — so check-in works with no signal
 * and syncs automatically later.
 */
@Singleton
class ShiftRepository @Inject constructor(
    private val shiftDao: ShiftDao,
    private val remote: FirebaseDataSource
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun observeOfficerShifts(officerId: String): Flow<List<Shift>> {
        // Keep the local cache fresh from Firestore in the background.
        scope.launch {
            remote.observeOfficerShifts(officerId).collect { remoteShifts ->
                // Never overwrite a local change that has not synced yet.
                val pendingIds = shiftDao.pendingSync().map { it.id }.toSet()
                shiftDao.upsertAll(remoteShifts.filter { it.id !in pendingIds })
            }
        }
        return shiftDao.observeShiftsForOfficer(officerId)
    }

    fun observeTodayShifts(dayStart: Long, dayEnd: Long): Flow<List<Shift>> {
        scope.launch {
            remote.observeAllShifts().collect { shiftDao.upsertAll(it) }
        }
        return shiftDao.observeShiftsForDay(dayStart, dayEnd)
    }

    /**
     * Records check-in with timestamp and location. Saved locally first,
     * so it succeeds offline; the manager sees it as soon as it syncs.
     */
    suspend fun checkIn(shiftId: String, latitude: Double?, longitude: Double?) {
        val shift = shiftDao.getShift(shiftId) ?: return
        val updated = shift.copy(
            status = ShiftStatus.CHECKED_IN,
            checkInTime = System.currentTimeMillis(),
            checkInLat = latitude,
            checkInLng = longitude,
            syncPending = true
        )
        shiftDao.update(updated)
        syncShift(updated)
    }

    suspend fun checkOut(shiftId: String) {
        val shift = shiftDao.getShift(shiftId) ?: return
        val updated = shift.copy(
            status = ShiftStatus.COMPLETED,
            checkOutTime = System.currentTimeMillis(),
            syncPending = true
        )
        shiftDao.update(updated)
        syncShift(updated)
    }

    /** Uploads one shift; on failure it stays pending for the next sync. */
    private suspend fun syncShift(shift: Shift) {
        runCatching { remote.saveShift(shift) }
            .onSuccess { shiftDao.update(shift.copy(syncPending = false)) }
    }

    /** Call when connectivity returns to flush offline changes. */
    suspend fun syncPending() {
        shiftDao.pendingSync().forEach { syncShift(it) }
    }
}
