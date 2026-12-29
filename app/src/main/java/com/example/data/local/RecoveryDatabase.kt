package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RecoveryCaseEntity::class,
        CaseActionEntity::class,
        AppealEntity::class,
        ChatMessageEntity::class,
        CyberScanEntity::class,
        VisionScanEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RecoveryDatabase : RoomDatabase() {
    abstract fun recoveryDao(): RecoveryDao

    companion object {
        @Volatile
        private var instance: RecoveryDatabase? = null

        fun getInstance(context: Context): RecoveryDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RecoveryDatabase::class.java,
                    "recovery_ai_infinity.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    instance = it
                }
            }
        }
    }
}
