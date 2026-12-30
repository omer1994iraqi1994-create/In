package com.example.data.util

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.example.data.local.AppealEntity
import com.example.data.local.RecoveryCaseEntity
import com.example.data.local.VaultFileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.security.MessageDigest

data class FileRiskAssessment(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val sha256: String,
    val riskScore: Int,
    val riskLevel: String, // "SAFE", "WARN", "HIGH"
    val findingsAr: List<String>,
    val findingsEn: List<String>
)

data class DuplicateGroup(
    val sha256: String,
    val files: List<VaultFileEntity>,
    val reclaimableBytes: Long
)

data class ScanSummary(
    val scannedFiles: List<VaultFileEntity>,
    val totalBytes: Long,
    val backupCandidates: Int,
    val riskyFiles: Int
)

/**
 * Real Android Storage Access Framework (SAF) file indexer, SHA-256 integrity verifier,
 * duplicate detector, risk analyzer, and JSON vault backup/restore engine.
 */
object QuantumFileEngine {

    private val dangerousExtensions = setOf("exe", "bat", "cmd", "sh", "scr", "vbs", "js", "jar", "msi", "apk", "ps1", "dex")
    private val backupExtensions = setOf("zip", "bak", "tar", "gz", "7z", "db", "sqlite", "json", "enc")
    private val docExtensions = setOf("pdf", "doc", "docx", "txt", "csv", "xlsx", "pptx", "rtf", "md")
    private val photoExtensions = setOf("jpg", "jpeg", "png", "webp", "heic", "bmp", "gif")
    private val videoExtensions = setOf("mp4", "mkv", "mov", "avi", "webm", "3gp")
    private val audioExtensions = setOf("mp3", "wav", "m4a", "aac", "ogg", "flac", "opus")

    suspend fun scanDirectoryTree(
        context: Context,
        treeUri: Uri,
        maxFiles: Int = 120
    ): ScanSummary = withContext(Dispatchers.IO) {
        val root = DocumentFile.fromTreeUri(context, treeUri)
            ?: return@withContext ScanSummary(emptyList(), 0L, 0, 0)
        val collected = mutableListOf<VaultFileEntity>()
        val now = System.currentTimeMillis()
        var totalBytes = 0L
        var backupCount = 0
        var riskyCount = 0

        fun walk(dir: DocumentFile, depth: Int) {
            if (depth > 3 || collected.size >= maxFiles) return
            val children = runCatching { dir.listFiles() }.getOrDefault(emptyArray())
            for (child in children) {
                if (collected.size >= maxFiles) break
                if (child.isDirectory) {
                    walk(child, depth + 1)
                } else if (child.isFile) {
                    val name = child.name ?: "unnamed"
                    val mime = child.type ?: "application/octet-stream"
                    val size = child.length().coerceAtLeast(0L)
                    val category = classifyFile(name, mime)
                    val isBackup = category == "BACKUP" || name.lowercase().contains("backup")
                    val sha = if (size in 1..(25L * 1024 * 1024)) {
                        computeSha256(context.contentResolver.openInputStream(child.uri))
                    } else {
                        "LARGE_FILE_${size}_${child.lastModified()}"
                    }
                    val risk = evaluateRisk(name, mime, size, sha)
                    if (isBackup) backupCount++
                    if (risk.riskLevel != "SAFE") riskyCount++
                    totalBytes += size
                    collected.add(
                        VaultFileEntity(
                            uriString = child.uri.toString(),
                            displayName = name,
                            mimeType = mime,
                            category = category,
                            sizeBytes = size,
                            lastModifiedMillis = child.lastModified(),
                            sha256 = sha,
                            integrityStatus = if (sha.length == 64) "VERIFIED" else "UNCHECKED",
                            riskLevel = risk.riskLevel,
                            isBackupCandidate = isBackup,
                            lastScannedMillis = now
                        )
                    )
                }
            }
        }

        walk(root, 0)
        ScanSummary(collected, totalBytes, backupCount, riskyCount)
    }

    suspend fun inspectSingleFile(context: Context, uri: Uri): FileRiskAssessment =
        withContext(Dispatchers.IO) {
            val doc = DocumentFile.fromSingleUri(context, uri)
            val name = doc?.name ?: uri.lastPathSegment ?: "unknown_file"
            val mime = context.contentResolver.getType(uri) ?: doc?.type ?: "application/octet-stream"
            val size = (doc?.length() ?: 0L).coerceAtLeast(0L)
            val sha = computeSha256(context.contentResolver.openInputStream(uri))
            evaluateRisk(name, mime, size, sha)
        }

    suspend fun verifyFileIntegrity(context: Context, file: VaultFileEntity): String =
        withContext(Dispatchers.IO) {
            if (file.sha256.length != 64) return@withContext "UNCHECKED"
            val uri = Uri.parse(file.uriString)
            val currentHash = computeSha256(runCatching { context.contentResolver.openInputStream(uri) }.getOrNull())
            when {
                currentHash.isEmpty() -> "UNCHECKED"
                currentHash.equals(file.sha256, ignoreCase = true) -> "VERIFIED"
                else -> "CHANGED"
            }
        }

    fun findExactDuplicates(files: List<VaultFileEntity>): List<DuplicateGroup> {
        return files
            .filter { it.sha256.length == 64 && it.sizeBytes > 0L }
            .groupBy { it.sha256 }
            .values
            .filter { it.size > 1 }
            .map { group ->
                val reclaimable = group.first().sizeBytes * (group.size - 1)
                DuplicateGroup(group.first().sha256, group, reclaimable)
            }
            .sortedByDescending { it.reclaimableBytes }
    }

    fun classifyFile(name: String, mime: String): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        val m = mime.lowercase()
        return when {
            ext in photoExtensions || m.startsWith("image/") -> "PHOTO"
            ext in videoExtensions || m.startsWith("video/") -> "VIDEO"
            ext in audioExtensions || m.startsWith("audio/") -> "AUDIO"
            ext in backupExtensions || name.lowercase().contains("backup") -> "BACKUP"
            ext in docExtensions || m.startsWith("text/") || m.contains("pdf") || m.contains("document") -> "DOCUMENT"
            else -> "OTHER"
        }
    }

    fun evaluateRisk(name: String, mime: String, sizeBytes: Long, sha256: String): FileRiskAssessment {
        val lower = name.lowercase()
        val parts = lower.split(".")
        val ext = if (parts.size >= 2) parts.last() else ""
        val findingsAr = mutableListOf<String>()
        val findingsEn = mutableListOf<String>()
        var score = 0

        if (parts.size >= 3) {
            val prev = parts[parts.size - 2]
            if (prev in (photoExtensions + docExtensions + videoExtensions) && ext in dangerousExtensions) {
                score += 65
                findingsAr.add("امتداد مزدوج خادع (.$prev.$ext) — أسلوب شائع لإخفاء البرمجيات الضارة.")
                findingsEn.add("Deceptive double extension (.$prev.$ext) commonly used to mask malware.")
            }
        }

        if (ext in dangerousExtensions) {
            score += if (ext == "apk") 35 else 50
            findingsAr.add("ملف تنفيذي أو نص برمجي (.$ext): تحقّق من مصدره الرسمي قبل الفتح أو التثبيت.")
            findingsEn.add("Executable or script file (.$ext): verify official origin before opening.")
        }

        if (sizeBytes == 0L) {
            score += 10
            findingsAr.add("حجم الملف صفر بايت (قد يكون تالفاً أو فارغاً).")
            findingsEn.add("Zero-byte file (possibly corrupted or empty).")
        }

        if (ext in photoExtensions && mime.contains("octet-stream")) {
            score += 15
            findingsAr.add("نوع MIME لا يطابق امتداد الصورة؛ يُنصح بفحصه قبل الفتح.")
            findingsEn.add("MIME type does not match image extension.")
        }

        if (findingsEn.isEmpty()) {
            findingsAr.add("لم تُرصد مؤشرات خطورة واضحة على بنية الملف أو امتداده.")
            findingsEn.add("No suspicious extension or structural anomaly detected.")
        }

        val bounded = score.coerceIn(0, 100)
        val level = when {
            bounded >= 50 -> "HIGH"
            bounded >= 20 -> "WARN"
            else -> "SAFE"
        }

        return FileRiskAssessment(name, mime, sizeBytes, sha256, bounded, level, findingsAr, findingsEn)
    }

    fun computeSha256(stream: InputStream?): String {
        if (stream == null) return ""
        return runCatching {
            stream.use { input ->
                val digest = MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(8192)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
                digest.digest().joinToString("") { "%02x".format(it) }
            }
        }.getOrDefault("")
    }

    fun buildVaultBackupJson(
        cases: List<RecoveryCaseEntity>,
        appeals: List<AppealEntity>,
        vaultFiles: List<VaultFileEntity>
    ): String {
        val root = JSONObject()
        root.put("app", "RECOVERY AI X INFINITY — TITAN X")
        root.put("schemaVersion", 2)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val casesArr = JSONArray()
        cases.forEach { c ->
            casesArr.put(
                JSONObject().apply {
                    put("caseCode", c.caseCode)
                    put("platformId", c.platformId)
                    put("accountHandle", c.accountHandle)
                    put("issueType", c.issueType)
                    put("status", c.status)
                    put("summary", c.summary)
                    put("hasRegisteredEmail", c.hasRegisteredEmail)
                    put("hasPhoneAccess", c.hasPhoneAccess)
                    put("hasGovernmentIdReady", c.hasGovernmentIdReady)
                    put("hasTwoFactorBackup", c.hasTwoFactorBackup)
                    put("hasRejectionNotice", c.hasRejectionNotice)
                    put("rejectionText", c.rejectionText)
                    put("completenessScore", c.completenessScore)
                    put("submittedAtMillis", c.submittedAtMillis)
                    put("reminderAtMillis", c.reminderAtMillis)
                }
            )
        }
        root.put("cases", casesArr)

        val appealsArr = JSONArray()
        appeals.forEach { a ->
            appealsArr.put(
                JSONObject().apply {
                    put("platformId", a.platformId)
                    put("issueType", a.issueType)
                    put("languageCode", a.languageCode)
                    put("tone", a.tone)
                    put("subject", a.subject)
                    put("body", a.body)
                    put("truthConfirmed", a.truthConfirmed)
                    put("createdAtMillis", a.createdAtMillis)
                }
            )
        }
        root.put("appeals", appealsArr)
        root.put("indexedFilesCount", vaultFiles.size)
        return root.toString(2)
    }

    fun parseBackupCases(jsonString: String): Pair<List<RecoveryCaseEntity>, List<AppealEntity>> {
        val root = JSONObject(jsonString)
        val now = System.currentTimeMillis()
        val parsedCases = mutableListOf<RecoveryCaseEntity>()
        val casesArr = root.optJSONArray("cases") ?: JSONArray()
        for (i in 0 until casesArr.length()) {
            val o = casesArr.getJSONObject(i)
            parsedCases.add(
                RecoveryCaseEntity(
                    caseCode = o.optString("caseCode", "RX-RST-$i"),
                    platformId = o.optString("platformId", "instagram"),
                    accountHandle = o.optString("accountHandle", "@restored"),
                    issueType = o.optString("issueType", "disabled"),
                    status = o.optString("status", "diagnosing"),
                    summary = o.optString("summary", ""),
                    hasRegisteredEmail = o.optBoolean("hasRegisteredEmail", false),
                    hasPhoneAccess = o.optBoolean("hasPhoneAccess", false),
                    hasGovernmentIdReady = o.optBoolean("hasGovernmentIdReady", false),
                    hasTwoFactorBackup = o.optBoolean("hasTwoFactorBackup", false),
                    hasRejectionNotice = o.optBoolean("hasRejectionNotice", false),
                    rejectionText = o.optString("rejectionText", ""),
                    submittedAtMillis = o.optLong("submittedAtMillis", now),
                    reminderAtMillis = o.optLong("reminderAtMillis", now),
                    completenessScore = o.optInt("completenessScore", 25),
                    lastUpdatedMillis = now
                )
            )
        }

        val parsedAppeals = mutableListOf<AppealEntity>()
        val appealsArr = root.optJSONArray("appeals") ?: JSONArray()
        for (i in 0 until appealsArr.length()) {
            val o = appealsArr.getJSONObject(i)
            parsedAppeals.add(
                AppealEntity(
                    caseId = null,
                    platformId = o.optString("platformId", "instagram"),
                    issueType = o.optString("issueType", "disabled"),
                    languageCode = o.optString("languageCode", "en"),
                    tone = o.optString("tone", "formal"),
                    subject = o.optString("subject", "Restored Appeal"),
                    body = o.optString("body", ""),
                    truthConfirmed = o.optBoolean("truthConfirmed", true),
                    createdAtMillis = o.optLong("createdAtMillis", now)
                )
            )
        }
        return parsedCases to parsedAppeals
    }

    fun formatBytes(bytes: Long): String {
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format("%.2f GB", bytes / gb)
            bytes >= mb -> String.format("%.1f MB", bytes / mb)
            bytes >= kb -> String.format("%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }
}
