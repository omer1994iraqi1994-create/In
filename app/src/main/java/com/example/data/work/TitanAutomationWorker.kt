package com.example.data.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.local.RecoveryDatabase
import com.example.data.local.SecurityAlertEntity
import com.example.data.util.QuantumFileEngine
import java.util.concurrent.TimeUnit

class TitanAutomationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val ruleId = inputData.getString(KEY_RULE_ID) ?: return Result.failure()
        val dao = RecoveryDatabase.getInstance(applicationContext).recoveryDao()
        val now = System.currentTimeMillis()

        val summary = when (ruleId) {
            RULE_DUPLICATE_AUDIT -> {
                val files = dao.getAllVaultFilesSnapshot()
                val dups = QuantumFileEngine.findExactDuplicates(files)
                val reclaim = QuantumFileEngine.formatBytes(dups.sumOf { it.reclaimableBytes })
                "Scanned ${files.size} indexed files • ${dups.size} duplicate group(s) ($reclaim)"
            }
            RULE_BACKUP_REMINDER -> {
                val cases = dao.getAllCasesSnapshot()
                val due = cases.count { it.reminderAtMillis <= now && it.status != "resolved" && it.status != "closed" }
                if (due > 0) {
                    dao.insertSecurityAlert(
                        SecurityAlertEntity(
                            source = "AUTOMATION",
                            severity = "LOW",
                            title = "Case Follow-Up & Backup Check",
                            detail = "$due active recovery case(s) due for follow-up.",
                            isResolved = false,
                            timestampMillis = now
                        )
                    )
                }
                "Checked ${cases.size} cases • $due due for follow-up"
            }
            RULE_INTEGRITY_CHECK -> {
                val files = dao.getAllVaultFilesSnapshot()
                var changed = 0
                files.take(25).forEach { file ->
                    val status = QuantumFileEngine.verifyFileIntegrity(applicationContext, file)
                    if (status == "CHANGED") {
                        changed++
                        dao.updateVaultFile(file.copy(integrityStatus = status))
                        dao.insertSecurityAlert(
                            SecurityAlertEntity(
                                source = "AUTOMATION",
                                severity = "HIGH",
                                title = "File Integrity Changed",
                                detail = "${file.displayName} SHA-256 hash no longer matches indexed value.",
                                isResolved = false,
                                timestampMillis = now
                            )
                        )
                    }
                }
                "Verified up to ${files.take(25).size} file hashes • $changed changed"
            }
            else -> "Audit executed at $now"
        }

        dao.updateAutomationRuleRun(ruleId, now, summary)
        return Result.success(workDataOf("summary" to summary))
    }

    companion object {
        const val KEY_RULE_ID = "rule_id"
        const val RULE_DUPLICATE_AUDIT = "duplicate_audit"
        const val RULE_BACKUP_REMINDER = "backup_reminder"
        const val RULE_INTEGRITY_CHECK = "integrity_check"

        fun schedulePeriodic(context: Context, ruleId: String, intervalHours: Int) {
            val request = PeriodicWorkRequestBuilder<TitanAutomationWorker>(
                intervalHours.coerceAtLeast(1).toLong(),
                TimeUnit.HOURS
            )
                .setInputData(workDataOf(KEY_RULE_ID to ruleId))
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "titan_periodic_$ruleId",
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancelPeriodic(context: Context, ruleId: String) {
            WorkManager.getInstance(context).cancelUniqueWork("titan_periodic_$ruleId")
        }

        fun runNow(context: Context, ruleId: String) {
            val request = OneTimeWorkRequestBuilder<TitanAutomationWorker>()
                .setInputData(workDataOf(KEY_RULE_ID to ruleId))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "titan_once_$ruleId",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
