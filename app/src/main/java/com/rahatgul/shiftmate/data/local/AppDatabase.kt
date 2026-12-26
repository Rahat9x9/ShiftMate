package com.rahatgul.shiftmate.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.rahatgul.shiftmate.data.model.Incident
import com.rahatgul.shiftmate.data.model.IncidentType
import com.rahatgul.shiftmate.data.model.Severity
import com.rahatgul.shiftmate.data.model.AlertStatus
import com.rahatgul.shiftmate.data.model.AlertType
import com.rahatgul.shiftmate.data.model.PatrolCheckpoint
import com.rahatgul.shiftmate.data.model.PatrolScan
import com.rahatgul.shiftmate.data.model.PhotoEvidence
import com.rahatgul.shiftmate.data.model.SafetyAlert
import com.rahatgul.shiftmate.data.model.ScanMethod
import com.rahatgul.shiftmate.data.model.Shift
import com.rahatgul.shiftmate.data.model.ShiftStatus
import com.rahatgul.shiftmate.data.model.WelfareCheck
import com.rahatgul.shiftmate.data.model.WelfareStatus

/** Stores enums as their names so the database stays human-readable. */
class Converters {
    @TypeConverter fun statusToString(v: ShiftStatus) = v.name
    @TypeConverter fun stringToStatus(v: String) = ShiftStatus.valueOf(v)
    @TypeConverter fun typeToString(v: IncidentType) = v.name
    @TypeConverter fun stringToType(v: String) = IncidentType.valueOf(v)
    @TypeConverter fun severityToString(v: Severity) = v.name
    @TypeConverter fun stringToSeverity(v: String) = Severity.valueOf(v)
    @TypeConverter fun welfareToString(v: WelfareStatus) = v.name
    @TypeConverter fun stringToWelfare(v: String) = WelfareStatus.valueOf(v)
    @TypeConverter fun alertTypeToString(v: AlertType) = v.name
    @TypeConverter fun stringToAlertType(v: String) = AlertType.valueOf(v)
    @TypeConverter fun alertStatusToString(v: AlertStatus) = v.name
    @TypeConverter fun stringToAlertStatus(v: String) = AlertStatus.valueOf(v)
    @TypeConverter fun scanMethodToString(v: ScanMethod) = v.name
    @TypeConverter fun stringToScanMethod(v: String) = ScanMethod.valueOf(v)
}

/**
 * Local cache. The app reads from Room first (instant, works offline)
 * while Firestore listeners keep Room up to date in the background.
 */
@Database(
    entities = [
        Shift::class, Incident::class, WelfareCheck::class,
        SafetyAlert::class, PatrolCheckpoint::class, PatrolScan::class,
        PhotoEvidence::class
    ],
    version = 2, exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shiftDao(): ShiftDao
    abstract fun incidentDao(): IncidentDao
    abstract fun safetyDao(): SafetyDao
    abstract fun patrolDao(): PatrolDao
    abstract fun evidenceDao(): EvidenceDao
}
