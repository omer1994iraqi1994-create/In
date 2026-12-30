package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        RecoveryCaseEntity::class,
        CaseActionEntity::class,
        AppealEntity::class,
        ChatMessageEntity::class,
        CyberScanEntity::class,
        VisionScanEntity::class,
        VaultFileEntity::class,
        SecurityAlertEntity::class,
        AutomationRuleEntity::class,
        UserMemoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RecoveryDatabase : RoomDatabase() {
    abstract fun recoveryDao(): RecoveryDao

    companion object {
        @Volatile
        private var instance: RecoveryDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `vault_files` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `uriString` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `mimeType` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `sizeBytes` INTEGER NOT NULL,
                        `lastModifiedMillis` INTEGER NOT NULL,
                        `sha256` TEXT NOT NULL,
                        `integrityStatus` TEXT NOT NULL,
                        `riskLevel` TEXT NOT NULL,
                        `isBackupCandidate` INTEGER NOT NULL,
                        `lastScannedMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_vault_files_category` ON `vault_files` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_vault_files_sha256` ON `vault_files` (`sha256`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_vault_files_displayName` ON `vault_files` (`displayName`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `security_alerts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `source` TEXT NOT NULL,
                        `severity` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `detail` TEXT NOT NULL,
                        `isResolved` INTEGER NOT NULL,
                        `timestampMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_security_alerts_severity` ON `security_alerts` (`severity`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_security_alerts_timestampMillis` ON `security_alerts` (`timestampMillis`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `automation_rules` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `nameAr` TEXT NOT NULL,
                        `nameEn` TEXT NOT NULL,
                        `descriptionAr` TEXT NOT NULL,
                        `descriptionEn` TEXT NOT NULL,
                        `intervalHours` INTEGER NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `lastRunMillis` INTEGER NOT NULL,
                        `lastResultSummary` TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_memories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `memoryKey` TEXT NOT NULL,
                        `memoryValue` TEXT NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): RecoveryDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RecoveryDatabase::class.java,
                    "recovery_ai_infinity.db"
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
