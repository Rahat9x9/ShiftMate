package com.rahatgul.shiftmate.data.repository

import com.rahatgul.shiftmate.data.local.IncidentDao
import com.rahatgul.shiftmate.data.model.Incident
import com.rahatgul.shiftmate.data.remote.FirebaseDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for incident reports. Same offline-first
 * pattern as shifts: save locally first, upload photo + report when
 * the network allows, so no incident report is ever lost on site.
 */
@Singleton
class IncidentRepository @Inject constructor(
    private val incidentDao: IncidentDao,
    private val remote: FirebaseDataSource
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun observeIncidents(): Flow<List<Incident>> {
        scope.launch {
            remote.observeIncidents().collect { remoteIncidents ->
                val pendingIds = incidentDao.pendingSync().map { it.id }.toSet()
                incidentDao.upsertAll(remoteIncidents.filter { it.id !in pendingIds })
            }
        }
        return incidentDao.observeAll()
    }

    /**
     * Saves a new incident. Returns immediately after the local save;
     * upload continues in the background.
     */
    suspend fun submitIncident(incident: Incident) {
        val toSave = incident.copy(
            id = incident.id.ifBlank { UUID.randomUUID().toString() },
            syncPending = true
        )
        incidentDao.insert(toSave)
        scope.launch { syncIncident(toSave) }
    }

    private suspend fun syncIncident(incident: Incident) {
        runCatching {
            var toUpload = incident
            // Upload the photo first so the report can reference its URL.
            if (incident.localPhotoPath != null && incident.photoUrl == null) {
                val url = remote.uploadIncidentPhoto(incident.id, incident.localPhotoPath)
                toUpload = incident.copy(photoUrl = url)
            }
            remote.saveIncident(toUpload)
            incidentDao.update(toUpload.copy(syncPending = false))
        }
        // On failure the incident stays syncPending and retries later.
    }

    suspend fun syncPending() {
        incidentDao.pendingSync().forEach { syncIncident(it) }
    }
}
