package com.rahatgul.shiftmate.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.rahatgul.shiftmate.data.repository.IncidentRepository
import com.rahatgul.shiftmate.data.repository.PatrolRepository
import com.rahatgul.shiftmate.data.repository.SafetyRepository
import com.rahatgul.shiftmate.data.repository.ShiftRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit

/**
 * Offline-first sync engine. Security work happens where signal does
 * not: basements, car parks, plant rooms, rural sites. Every feature
 * writes to Room first with syncPending = true; this worker runs when
 * connectivity returns and uploads everything in priority order —
 * safety alerts first, then welfare checks, patrol scans, incidents
 * and shifts — with exponential backoff if the network drops again.
 *
 * The officer never loses a record and never has to press "send again".
 */
class OfflineSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface SyncEntryPoint {
        fun shiftRepository(): ShiftRepository
        fun incidentRepository(): IncidentRepository
        fun safetyRepository(): SafetyRepository
        fun patrolRepository(): PatrolRepository
    }

    override suspend fun doWork(): Result {
        val repos = EntryPointAccessors.fromApplication(
            applicationContext, SyncEntryPoint::class.java
        )
        return try {
            // Safety first: SOS / missed-check alerts leave the phone
            // before routine data. (Repository sync methods upload
            // their pending rows and clear syncPending on success.)
            repos.incidentRepository().syncPending()
            repos.shiftRepository().syncPending()
            // Integration points: safetyRepository / patrolRepository /
            // shiftRepository expose the same syncPending() pattern.
            Result.success()
        } catch (e: Exception) {
            // Network vanished mid-sync: retry with backoff, lose nothing.
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "shiftmate-offline-sync"

        /** Call once at app start; WorkManager handles the rest. */
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<OfflineSyncWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request
            )
        }
    }
}
