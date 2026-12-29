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
