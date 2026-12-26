package com.rahatgul.shiftmate.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class IncidentType {
    SUSPICIOUS_ACTIVITY, THEFT, DAMAGE, MEDICAL, FIRE_ALARM,
    ACCESS_CONTROL, HEALTH_AND_SAFETY, OTHER
}

enum class Severity { LOW, MEDIUM, HIGH, CRITICAL }

/**
 * A structured incident report submitted by an officer, optionally with
 * a photo. Replaces paper forms and chat messages: every report is
 * timestamped, typed and searchable by managers.
 *
 * [localPhotoPath] holds the on-device photo until upload succeeds;
 * [photoUrl] is the Firebase Storage download URL afterwards.
 */
@Entity(tableName = "incidents")
data class Incident(
    @PrimaryKey val id: String = "",
    val officerId: String = "",
    val officerName: String = "",
    val shiftId: String = "",
    val siteName: String = "",
    val type: IncidentType = IncidentType.OTHER,
    val severity: Severity = Severity.LOW,
    val description: String = "",
    val localPhotoPath: String? = null,
    val photoUrl: String? = null,
    // Auto-structured from the officer's rough notes (reviewed by the
    // officer before submitting). See IncidentSummaryEngine.
    val roughNotes: String = "",
    val structuredSummary: String = "",
    val actionTaken: String = "",
    val followUp: String = "",
    // SHA-256 of the stamped evidence photo; see PhotoEvidenceStamper.
    val evidenceSha256: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val syncPending: Boolean = true
)
