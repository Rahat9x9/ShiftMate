package com.rahatgul.shiftmate.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Lone-worker safety: the feature that protects the officer, not just
 * the rota. A guard alone at 3am in a car park has nobody to notice if
 * something goes wrong — so the app checks on them, and escalates by
 * itself if they stop answering.
 */
enum class WelfareStatus { PENDING, CONFIRMED_OK, MISSED, ESCALATED }

enum class AlertType { SOS_PANIC, MISSED_WELFARE_CHECK, MISSED_PATROL }
enum class AlertStatus { ACTIVE, ACKNOWLEDGED, RESOLVED }

/** One scheduled "are you OK?" check during a lone shift. */
@Entity(tableName = "welfare_checks")
data class WelfareCheck(
    @PrimaryKey val id: String = "",
    val officerId: String = "",
    val shiftId: String = "",
    /** When the officer must confirm by (epoch millis). */
    val dueAt: Long = 0L,
    val confirmedAt: Long? = null,
    val status: WelfareStatus = WelfareStatus.PENDING,
    // Last known position, refreshed at check-in and on every confirm,
    // so a manager knows where to send help even if the phone dies.
    val lastLat: Double? = null,
    val lastLng: Double? = null,
    val lastLocationAt: Long? = null,
    val syncPending: Boolean = true
)

/**
 * An escalation raised to managers. Created locally first (so it exists
 * even with no signal) and pushed to Firestore/FCM as soon as possible.
 */
@Entity(tableName = "safety_alerts")
data class SafetyAlert(
    @PrimaryKey val id: String = "",
    val officerId: String = "",
    val officerName: String = "",
    val shiftId: String = "",
    val siteName: String = "",
    val type: AlertType = AlertType.SOS_PANIC,
    val status: AlertStatus = AlertStatus.ACTIVE,
    val message: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val acknowledgedBy: String? = null,
    val syncPending: Boolean = true
)
