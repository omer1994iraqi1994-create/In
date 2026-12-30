package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "recovery_cases")
data class RecoveryCaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val caseCode: String,
    val platformId: String,
    val accountHandle: String,
    val issueType: String,
    val status: String,
    val summary: String,
    val hasRegisteredEmail: Boolean,
    val hasPhoneAccess: Boolean,
    val hasGovernmentIdReady: Boolean,
    val hasTwoFactorBackup: Boolean,
    val hasRejectionNotice: Boolean,
    val rejectionText: String,
    val submittedAtMillis: Long,
    val reminderAtMillis: Long,
    val completenessScore: Int,
    val lastUpdatedMillis: Long
)

@Entity(
    tableName = "case_actions",
    foreignKeys = [
        ForeignKey(
            entity = RecoveryCaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class CaseActionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val caseId: Long,
    val title: String,
    val detail: String,
    val actionType: String,
    val timestampMillis: Long
)

@Entity(tableName = "appeals")
data class AppealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val caseId: Long?,
    val platformId: String,
    val issueType: String,
    val languageCode: String,
    val tone: String,
    val subject: String,
    val body: String,
    val truthConfirmed: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val role: String, // "user" or "assistant"
    val content: String,
    val attachedImageUri: String?,
    val linkedCaseCode: String?,
    val isSampleAi: Boolean,
    val timestampMillis: Long
)

@Entity(tableName = "cyber_scans")
data class CyberScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val inputUrl: String,
    val host: String,
    val riskScore: Int,
    val verdict: String, // "OFFICIAL", "SUSPICIOUS", "DANGEROUS"
    val matchedPlatform: String?,
    val findingsSummary: String,
    val timestampMillis: Long
)

@Entity(tableName = "vision_scans")
data class VisionScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val imageUri: String,
    val platformId: String,
    val detectedIssueType: String,
    val extractedSnippet: String,
    val explanation: String,
    val recommendedAction: String,
    val timestampMillis: Long
)

// --- TITAN X ∞ v2 Entities ---

@Entity(
    tableName = "vault_files",
    indices = [Index("category"), Index("sha256"), Index("displayName")]
)
data class VaultFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val category: String, // "PHOTO", "VIDEO", "AUDIO", "DOCUMENT", "BACKUP", "OTHER"
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val sha256: String,
    val integrityStatus: String, // "VERIFIED", "CHANGED", "UNCHECKED"
    val riskLevel: String, // "SAFE", "WARN", "HIGH"
    val isBackupCandidate: Boolean,
    val lastScannedMillis: Long
)

@Entity(
    tableName = "security_alerts",
    indices = [Index("severity"), Index("timestampMillis")]
)
data class SecurityAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val source: String, // "URL_SCAN", "SCAM_MSG", "FILE_RISK", "AUTOMATION", "SOCIAL_EXPORT"
    val severity: String, // "LOW", "MEDIUM", "HIGH"
    val title: String,
    val detail: String,
    val isResolved: Boolean,
    val timestampMillis: Long
)

@Entity(tableName = "automation_rules")
data class AutomationRuleEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val nameEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val intervalHours: Int,
    val isEnabled: Boolean,
    val lastRunMillis: Long,
    val lastResultSummary: String
)

@Entity(tableName = "user_memories")
data class UserMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val memoryKey: String,
    val memoryValue: String,
    val isEnabled: Boolean,
    val updatedAtMillis: Long
)
