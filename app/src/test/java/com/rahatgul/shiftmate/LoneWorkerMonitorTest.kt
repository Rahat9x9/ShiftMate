package com.rahatgul.shiftmate

import com.rahatgul.shiftmate.data.model.WelfareCheck
import com.rahatgul.shiftmate.data.model.WelfareStatus
import com.rahatgul.shiftmate.domain.LoneWorkerMonitor
import org.junit.Assert.assertEquals
import org.junit.Test

class LoneWorkerMonitorTest {

    private val hour = 60 * 60_000L

    @Test fun `schedule creates hourly checks inside the shift`() {
        val checks = LoneWorkerMonitor.scheduleForShift(
            officerId = "o1", shiftId = "s1",
            shiftStart = 0L, shiftEnd = 12 * hour
        )
        assertEquals(11, checks.size)
        assertEquals(hour, checks.first().dueAt)
    }

    @Test fun `missed check escalates after grace period`() {
        val check = WelfareCheck(id = "c1", dueAt = 10 * hour)
        assertEquals(
            LoneWorkerMonitor.Decision.WAITING,
            LoneWorkerMonitor.decide(check, now = 9 * hour)
        )
        assertEquals(
            LoneWorkerMonitor.Decision.REMIND_OFFICER,
            LoneWorkerMonitor.decide(check, now = 10 * hour + 5 * 60_000L)
        )
        assertEquals(
            LoneWorkerMonitor.Decision.ESCALATE_TO_MANAGER,
            LoneWorkerMonitor.decide(check, now = 10 * hour + 11 * 60_000L)
        )
    }

    @Test fun `confirmed check never escalates`() {
        val check = WelfareCheck(
            id = "c1", dueAt = 0L, status = WelfareStatus.CONFIRMED_OK
        )
        assertEquals(
            LoneWorkerMonitor.Decision.DONE,
            LoneWorkerMonitor.decide(check, now = 99 * hour)
        )
    }
}
