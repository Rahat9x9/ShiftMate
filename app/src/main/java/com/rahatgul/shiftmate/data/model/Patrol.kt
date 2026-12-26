package com.rahatgul.shiftmate.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * QR / NFC patrol checkpoints. Clients pay for patrols they cannot see;
 * a paper logbook proves nothing. Each checkpoint is a printed QR code
 * (or NFC tag) fixed at a location — scanning it is time-stamped proof
 * the officer was physically there, and a missed round alerts the
 * manager while there is still time to act.
 */
enum class ScanMethod { QR, NFC, MANUAL_CODE }
enum class PatrolStatus { DUE, COMPLETED, MISSED }

@Entity(tableName = "patrol_checkpoints")
data class PatrolCheckpoint(
    @PrimaryKey val id: String = "",
    val siteName: String = "",
    /** Human label printed under the code, e.g. "Car Park B - Level 2". */
    val label: String = "",
    /** Payload encoded in the QR / NFC tag, e.g. "shiftmate://checkpoint/cp-014". */
    val code: String = "",
    /** Minutes between required visits, e.g. 60 = hourly patrol. */
    val intervalMinutes: Int = 60,
    /** Grace period before a patrol counts as missed. */
    val graceMinutes: Int = 15
)

@Entity(tableName = "patrol_scans")
data class PatrolScan(
    @PrimaryKey val id: String = "",
    val checkpointId: String = "",
    val checkpointLabel: String = "",
    val officerId: String = "",
    val shiftId: String = "",
    val method: ScanMethod = ScanMethod.QR,
    val scannedAt: Long = System.currentTimeMillis(),
    val lat: Double? = null,
    val lng: Double? = null,
    // Scans work fully offline (basements, plant rooms) and sync later;
    // the timestamp is the scan time, not the upload time.
    val syncPending: Boolean = true
)
