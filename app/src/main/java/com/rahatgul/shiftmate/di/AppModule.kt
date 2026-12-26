package com.rahatgul.shiftmate.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.rahatgul.shiftmate.data.local.AppDatabase
import com.rahatgul.shiftmate.data.local.EvidenceDao
import com.rahatgul.shiftmate.data.local.IncidentDao
import com.rahatgul.shiftmate.data.local.PatrolDao
import com.rahatgul.shiftmate.data.local.SafetyDao
import com.rahatgul.shiftmate.data.local.ShiftDao
import com.rahatgul.shiftmate.domain.IncidentSummaryEngine
import com.rahatgul.shiftmate.domain.OnDeviceIncidentSummaryEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Hilt providers for Firebase services and the Room database. */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "shiftmate.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideShiftDao(db: AppDatabase): ShiftDao = db.shiftDao()

    @Provides
    fun provideIncidentDao(db: AppDatabase): IncidentDao = db.incidentDao()

    @Provides
    fun provideSafetyDao(db: AppDatabase): SafetyDao = db.safetyDao()

    @Provides
    fun providePatrolDao(db: AppDatabase): PatrolDao = db.patrolDao()

    @Provides
    fun provideEvidenceDao(db: AppDatabase): EvidenceDao = db.evidenceDao()

    /** On-device by default: no network, no cost, no data leaves the phone. */
    @Provides @Singleton
    fun provideIncidentSummaryEngine(): IncidentSummaryEngine =
        OnDeviceIncidentSummaryEngine()
}
