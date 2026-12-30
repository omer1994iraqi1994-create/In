package com.example.data.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.local.AppealEntity
import com.example.data.local.RecoveryCaseEntity
import com.example.data.local.SecurityAlertEntity
import com.example.data.local.VaultFileEntity
import java.io.File

/**
 * Exports real CSV and TXT reports safely via Android FileProvider.
 */
object ExportEngine {

    fun exportAndShareFile(
        context: Context,
        file: File,
        mimeType: String,
        chooserTitle: String
    ): Result<File> = runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
        file
    }

    fun exportCasesCsv(context: Context, cases: List<RecoveryCaseEntity>): Result<File> = runCatching {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "RecoveryCases_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        sb.appendLine("caseCode,platformId,accountHandle,issueType,status,completenessScore,hasEmail,hasPhone,hasId,has2FA,submittedAt")
        cases.forEach { c ->
            sb.appendLine(
                listOf(
                    c.caseCode, c.platformId, csvEscape(c.accountHandle), c.issueType, c.status,
                    c.completenessScore.toString(), c.hasRegisteredEmail.toString(),
                    c.hasPhoneAccess.toString(), c.hasGovernmentIdReady.toString(),
                    c.hasTwoFactorBackup.toString(),
                    DateTimeUtils.formatDate(c.submittedAtMillis, false)
                ).joinToString(",")
            )
        }
        file.writeText(sb.toString())
        file
    }

    fun exportVaultCsv(context: Context, files: List<VaultFileEntity>): Result<File> = runCatching {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "TitanVault_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        sb.appendLine("displayName,category,mimeType,sizeBytes,integrityStatus,riskLevel,sha256")
        files.forEach { f ->
            sb.appendLine(
                listOf(
                    csvEscape(f.displayName), f.category, csvEscape(f.mimeType),
                    f.sizeBytes.toString(), f.integrityStatus, f.riskLevel, f.sha256
                ).joinToString(",")
            )
        }
        file.writeText(sb.toString())
        file
    }

    fun exportFullReportTxt(
        context: Context,
        cases: List<RecoveryCaseEntity>,
        appeals: List<AppealEntity>,
        alerts: List<SecurityAlertEntity>,
        files: List<VaultFileEntity>
    ): Result<File> = runCatching {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "TitanReport_${System.currentTimeMillis()}.txt")
        val sb = StringBuilder()
        sb.appendLine("==============================================")
        sb.appendLine("RECOVERY AI X INFINITY — TITAN X ∞ REPORT")
        sb.appendLine("Generated: ${DateTimeUtils.formatDateTime(System.currentTimeMillis(), false)}")
        sb.appendLine("==============================================")
        sb.appendLine("Cases: ${cases.size} | Appeals: ${appeals.size} | Indexed Files: ${files.size} | Security Alerts: ${alerts.size}")
        sb.appendLine()
        sb.appendLine("--- RECOVERY CASES ---")
        cases.forEach { c ->
            sb.appendLine("[${c.caseCode}] ${c.platformId.uppercase()} | ${c.accountHandle} | ${c.status} | ${c.completenessScore}%")
        }
        sb.appendLine()
        sb.appendLine("--- SECURITY ALERTS ---")
        alerts.take(25).forEach { a ->
            sb.appendLine("[${a.severity}] ${a.source}: ${a.title} — ${a.detail}")
        }
        sb.appendLine()
        sb.appendLine("--- INTEGRITY FILES ---")
        files.take(40).forEach { f ->
            sb.appendLine("${f.displayName} (${f.category}, ${QuantumFileEngine.formatBytes(f.sizeBytes)}) [${f.integrityStatus}/${f.riskLevel}]")
        }
        file.writeText(sb.toString())
        file
    }

    private fun csvEscape(value: String): String {
        val safe = value.replace("\"", "\"\"")
        return "\"$safe\""
    }
}
