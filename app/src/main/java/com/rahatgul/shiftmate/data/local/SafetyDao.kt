package com.rahatgul.shiftmate.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rahatgul.shiftmate.data.model.SafetyAlert
import com.rahatgul.shiftmate.data.model.WelfareCheck
import com.rahatgul.shiftmate.data.model.WelfareStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SafetyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheck(check: WelfareCheck)

    @Update suspend fun updateCheck(check: WelfareCheck)

    @Query("SELECT * FROM welfare_checks WHERE shiftId = :shiftId ORDER BY dueAt")
    fun observeChecks(shiftId: String): Flow<List<WelfareCheck>>

    @Query("SELECT * FROM welfare_checks WHERE status = :status AND dueAt < :now")
    suspend fun overdueChecks(
        status: WelfareStatus = WelfareStatus.PENDING,
        now: Long = System.currentTimeMillis()
    ): List<WelfareCheck>

    @Query("SELECT * FROM welfare_checks WHERE syncPending = 1")
    suspend fun pendingChecks(): List<WelfareCheck>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: SafetyAlert)

    @Update suspend fun updateAlert(alert: SafetyAlert)

    @Query("SELECT * FROM safety_alerts ORDER BY createdAt DESC")
    fun observeAlerts(): Flow<List<SafetyAlert>>

    @Query("SELECT * FROM safety_alerts WHERE syncPending = 1")
    suspend fun pendingAlerts(): List<SafetyAlert>
}
