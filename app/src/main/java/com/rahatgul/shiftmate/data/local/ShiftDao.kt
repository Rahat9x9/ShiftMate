package com.rahatgul.shiftmate.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rahatgul.shiftmate.data.model.Shift
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftDao {
    /** Officer's shifts, soonest first. Flow re-emits on every change. */
    @Query("SELECT * FROM shifts WHERE officerId = :officerId ORDER BY startTime ASC")
    fun observeShiftsForOfficer(officerId: String): Flow<List<Shift>>

    /** Manager view: every shift that overlaps today. */
    @Query("SELECT * FROM shifts WHERE startTime < :dayEnd AND endTime > :dayStart ORDER BY startTime ASC")
    fun observeShiftsForDay(dayStart: Long, dayEnd: Long): Flow<List<Shift>>

    @Query("SELECT * FROM shifts WHERE id = :id")
    suspend fun getShift(id: String): Shift?

    /** Local changes still waiting to reach Firestore. */
    @Query("SELECT * FROM shifts WHERE syncPending = 1")
    suspend fun pendingSync(): List<Shift>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(shifts: List<Shift>)

    @Update
    suspend fun update(shift: Shift)
}
