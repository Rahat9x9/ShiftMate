package com.rahatgul.shiftmate.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Lifecycle of a shift, from rota publication to completion. */
enum class ShiftStatus { SCHEDULED, CHECKED_IN, COMPLETED, MISSED }

/**
 * One shift at one site, assigned to one officer.
 *
 * The same class is used as the Room entity (offline cache) and mapped
 * to/from the Firestore document in shifts/{id}. Times are epoch millis
 * so sorting and "is this shift today?" checks stay simple.
 */
@Entity(tableName = "shifts")
data class Shift(
    @PrimaryKey val id: String = "",
    val officerId: String = "",
    val officerName: String = "",
    val siteName: String = "",
    val siteAddress: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val status: ShiftStatus = ShiftStatus.SCHEDULED,
    // Filled in when the officer checks in / out from the app.
    val checkInTime: Long? = null,
    val checkInLat: Double? = null,
    val checkInLng: Double? = null,
    val checkOutTime: Long? = null,
    // True when a local change has not reached Firestore yet (offline).
    val syncPending: Boolean = false
) {
    val isCheckedIn: Boolean get() = status == ShiftStatus.CHECKED_IN
}
