package com.rahatgul.shiftmate.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rahatgul.shiftmate.data.model.PatrolCheckpoint
import com.rahatgul.shiftmate.data.model.PatrolScan
import com.rahatgul.shiftmate.data.model.PhotoEvidence
import kotlinx.coroutines.flow.Flow

@Dao
interface PatrolDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCheckpoints(checkpoints: List<PatrolCheckpoint>)

    @Query("SELECT * FROM patrol_checkpoints WHERE siteName = :site ORDER BY label")
    fun observeCheckpoints(site: String): Flow<List<PatrolCheckpoint>>

    @Query("SELECT * FROM patrol_checkpoints WHERE code = :code LIMIT 1")
    suspend fun checkpointByCode(code: String): PatrolCheckpoint?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: PatrolScan)

    @Query("SELECT * FROM patrol_scans WHERE shiftId = :shiftId ORDER BY scannedAt DESC")
    fun observeScans(shiftId: String): Flow<List<PatrolScan>>

    @Query(
        "SELECT * FROM patrol_scans WHERE checkpointId = :checkpointId " +
            "ORDER BY scannedAt DESC LIMIT 1"
    )
    suspend fun lastScan(checkpointId: String): PatrolScan?

    @Query("SELECT * FROM patrol_scans WHERE syncPending = 1")
    suspend fun pendingScans(): List<PatrolScan>
}

@Dao
interface EvidenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(evidence: PhotoEvidence)

    @Query(
        "SELECT * FROM photo_evidence WHERE incidentId = :incidentId " +
            "ORDER BY capturedAt"
    )
    fun observeForIncident(incidentId: String): Flow<List<PhotoEvidence>>

    @Query("SELECT sha256 FROM photo_evidence ORDER BY capturedAt DESC LIMIT 1")
    suspend fun latestHash(): String?

    @Query("SELECT * FROM photo_evidence WHERE syncPending = 1")
    suspend fun pendingEvidence(): List<PhotoEvidence>
}
