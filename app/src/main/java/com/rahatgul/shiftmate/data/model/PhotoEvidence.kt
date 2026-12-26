package com.rahatgul.shiftmate.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tamper-evident photo evidence. A normal phone photo can be edited,
 * re-dated or taken somewhere else. ShiftMate stamps the capture time
 * and GPS location onto the image itself, then records a SHA-256 hash
 * of the stamped file. If anyone alters the photo afterwards, the hash
 * no longer matches — the evidence can be verified, not just believed.
 */
@Entity(tableName = "photo_evidence")
data class PhotoEvidence(
    @PrimaryKey val id: String = "",
    val incidentId: String = "",
    val officerId: String = "",
    val localPath: String = "",
    val photoUrl: String? = null,
    val capturedAt: Long = System.currentTimeMillis(),
    val lat: Double? = null,
    val lng: Double? = null,
    /** SHA-256 (hex) of the stamped image file at capture time. */
    val sha256: String = "",
    /**
     * Hash of the previous evidence record for this shift. Chaining
     * hashes makes deleting or reordering photos detectable, the same
     * idea as a blockchain ledger, without needing a blockchain.
     */
    val previousHash: String? = null,
    val syncPending: Boolean = true
)
