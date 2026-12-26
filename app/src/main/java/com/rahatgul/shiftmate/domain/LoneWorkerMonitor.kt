package com.rahatgul.shiftmate.domain

import com.rahatgul.shiftmate.data.model.WelfareCheck
import com.rahatgul.shiftmate.data.model.WelfareStatus

/**
 * Pure decision logic for lone-worker escalation, kept free of Android
 * and Firebase so it can be unit-tested (see LoneWorkerMonitorTest).
 *
 * Timeline for one check (default: every 60 min, 10 min grace):
 *   dueAt ──► reminder notification ──► grace expires ──► MISSED
 *          ──► SafetyAlert to manager with last known location
 */
object LoneWorkerMonitor {

    const val DEFAULT_INTERVAL_MINUTES = 60
    const val DEFAULT_GRACE_MINUTES = 10

    /** Builds the schedule of welfare checks for a whole shift. */
    fun scheduleForShift(
        officerId: String,
        shiftId: String,
        shiftStart: Long,
        shiftEnd: Long,
        intervalMinutes: Int = DEFAULT_INTERVAL_MINUTES
    ): List<WelfareCheck> {
        val step = intervalMinutes * 60_000L
        val checks = mutableListOf<WelfareCheck>()
        var due = shiftStart + step
        var n = 1
        while (due < shiftEnd) {
            checks += WelfareCheck(
                id = "$shiftId-welfare-$n",
                officerId = officerId,
                shiftId = shiftId,
                dueAt = due
            )
            due += step; n++
        }
        return checks
    }

    enum class Decision { WAITING, REMIND_OFFICER, ESCALATE_TO_MANAGER, DONE }

    fun decide(
        check: WelfareCheck,
        now: Long,
        graceMinutes: Int = DEFAULT_GRACE_MINUTES
    ): Decision = when {
        check.status == WelfareStatus.CONFIRMED_OK -> Decision.DONE
        check.status == WelfareStatus.ESCALATED -> Decision.DONE
        now < check.dueAt -> Decision.WAITING
        now <= check.dueAt + graceMinutes * 60_000L -> Decision.REMIND_OFFICER
        else -> Decision.ESCALATE_TO_MANAGER
    }

    /** Minutes until the next check is due; negative = overdue. */
    fun minutesUntilDue(check: WelfareCheck, now: Long): Long =
        (check.dueAt - now) / 60_000L
}
