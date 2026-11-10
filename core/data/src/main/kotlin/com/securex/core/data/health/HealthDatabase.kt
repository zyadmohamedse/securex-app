package com.securex.core.data.health

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "health_snapshot")
data class HealthSnapshotRow(
    @PrimaryKey val id: Int = 1,
    val checkedAtMillis: Long,
    val policyVersion: String
)

@Entity(tableName = "health_checks")
data class HealthCheckRow(
    @PrimaryKey val checkId: String,
    val availability: String,
    val outcome: String,
    val observation: String,
    val number: Long?
)

@Entity(tableName = "health_issues")
data class HealthIssueRow(
    @PrimaryKey val id: String,
    val checkId: String,
    val severity: String,
    val status: String,
    val observedAtMillis: Long,
    val action: String
)

@Entity(tableName = "health_events")
data class HealthEventRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val checkId: String,
    val change: String,
    val assessedAtMillis: Long,
    val policyVersion: String
)

@Dao
abstract class HealthDao {
    @Query("SELECT * FROM health_events ORDER BY id DESC LIMIT 100")
    abstract fun observeEvents(): Flow<List<HealthEventRow>>

    @Insert abstract suspend fun insertEvents(events: List<HealthEventRow>)

    @Query(
        "DELETE FROM health_events WHERE id NOT IN (SELECT id FROM health_events ORDER BY id DESC LIMIT 100)"
    )
    abstract suspend fun trimEvents()

    @Query("DELETE FROM health_events")
    abstract suspend fun deleteEvents()

    @Query("SELECT * FROM health_snapshot WHERE id = 1")
    abstract fun observeRevision(): Flow<HealthSnapshotRow?>

    @Query("SELECT * FROM health_snapshot WHERE id = 1")
    abstract suspend fun revision(): HealthSnapshotRow?

    @Query("SELECT * FROM health_checks ORDER BY checkId")
    abstract suspend fun checks(): List<HealthCheckRow>

    @Query("SELECT * FROM health_issues ORDER BY id")
    abstract suspend fun issues(): List<HealthIssueRow>

    @Query("DELETE FROM health_snapshot")
    abstract suspend fun deleteSnapshot()

    @Query("DELETE FROM health_checks")
    abstract suspend fun deleteChecks()

    @Query("DELETE FROM health_issues")
    abstract suspend fun deleteIssues()

    @Insert abstract suspend fun insertSnapshot(snapshot: HealthSnapshotRow)

    @Insert abstract suspend fun insertChecks(checks: List<HealthCheckRow>)

    @Insert abstract suspend fun insertIssues(issues: List<HealthIssueRow>)

    @Transaction
    open suspend fun replace(
        snapshot: HealthSnapshotRow,
        checks: List<HealthCheckRow>,
        issues: List<HealthIssueRow>
    ) {
        deleteIssues()
        deleteChecks()
        deleteSnapshot()
        insertChecks(checks)
        insertIssues(issues)
        insertSnapshot(snapshot)
    }

    @Transaction
    open suspend fun clear() {
        deleteEvents()
        deleteIssues()
        deleteChecks()
        deleteSnapshot()
    }
}

/** Separate database: Phase 3 URL history and consent are never reset/migrated by health work. */
@Database(
    entities = [
        HealthSnapshotRow::class,
        HealthCheckRow::class,
        HealthIssueRow::class,
        HealthEventRow::class
    ],
    version = 2,
    exportSchema = true
)
abstract class HealthDatabase : RoomDatabase() {
    abstract fun healthDao(): HealthDao

    companion object {
        /** Preserve all v1 facts. Migration adds no synthetic past events. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `health_events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `checkId` TEXT NOT NULL, `change` TEXT NOT NULL, `assessedAtMillis` INTEGER NOT NULL, `policyVersion` TEXT NOT NULL)"
                )
            }
        }
    }
}
