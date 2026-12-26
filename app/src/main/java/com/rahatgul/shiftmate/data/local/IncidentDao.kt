package com.rahatgul.shiftmate.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rahatgul.shiftmate.data.model.Incident
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {
    @Query("SELECT * FROM incidents ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Incident>>

    @Query("SELECT * FROM incidents WHERE officerId = :officerId ORDER BY createdAt DESC")
    fun observeForOfficer(officerId: String): Flow<List<Incident>>

    @Query("SELECT * FROM incidents WHERE syncPending = 1")
    suspend fun pendingSync(): List<Incident>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(incident: Incident)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(incidents: List<Incident>)

    @Update
    suspend fun update(incident: Incident)
}
