package com.example.data.repository

import com.example.data.local.AppealEntity
import com.example.data.local.CaseActionEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CyberScanEntity
import com.example.data.local.RecoveryCaseEntity
import com.example.data.local.RecoveryDao
import com.example.data.local.VisionScanEntity
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class RecoveryRepository(
    private val dao: RecoveryDao,
    private val aiRepository: AiRepository
) {
    val cases: Flow<List<RecoveryCaseEntity>> = dao.observeCases()
    val allActions: Flow<List<CaseActionEntity>> = dao.observeAllActions()
    val appeals: Flow<List<AppealEntity>> = dao.observeAppeals()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeChatMessages()
    val cyberScans: Flow<List<CyberScanEntity>> = dao.observeCyberScans()
    val visionScans: Flow<List<VisionScanEntity>> = dao.observeVisionScans()

    fun observeCase(caseId: Long): Flow<RecoveryCaseEntity?> = dao.observeCaseById(caseId)
    fun observeActionsForCase(caseId: Long): Flow<List<CaseActionEntity>> = dao.observeActionsForCase(caseId)

    suspend fun createCase(
        platformId: String,
        accountHandle: String,
        issueType: String,
        summary: String,
        hasEmail: Boolean,
        hasPhone: Boolean,
        hasId: Boolean,
        hasTwoFactor: Boolean,
        hasRejection: Boolean,
        rejectionText: String,
        reminderDays: Int,
        isArabic: Boolean
    ): Long {
        val now = System.currentTimeMillis()
        val code = "RX-${platformId.take(2).uppercase()}-${Random.nextInt(1000, 9999)}"
        val draft = RecoveryCaseEntity(
            caseCode = code,
            platformId = platformId,
            accountHandle = accountHandle.trim().ifEmpty { "@account" },
            issueType = issueType,
            status = "diagnosing",
            summary = summary.trim(),
            hasRegisteredEmail = hasEmail,
            hasPhoneAccess = hasPhone,
            hasGovernmentIdReady = hasId,
            hasTwoFactorBackup = hasTwoFactor,
            hasRejectionNotice = hasRejection,
            rejectionText = rejectionText.trim(),
            submittedAtMillis = now,
            reminderAtMillis = now + TimeUnit.DAYS.toMillis(reminderDays.coerceAtLeast(1).toLong()),
            completenessScore = 0,
            lastUpdatedMillis = now
        )
        val assessment = aiRepository.assessCase(draft)
        val id = dao.insertCase(draft.copy(completenessScore = assessment.completenessScore))
        dao.insertAction(
            CaseActionEntity(
                caseId = id,
                title = if (isArabic) "تم فتح ملف القضية" else "Case File Opened",
                detail = if (isArabic) "جاهزية مبدئية: ${assessment.completenessScore}%" else "Initial readiness: ${assessment.completenessScore}%",
                actionType = "created",
                timestampMillis = now
            )
        )
        return id
    }

    suspend fun updateCaseStatus(caseEntity: RecoveryCaseEntity, newStatus: String, isArabic: Boolean) {
        val now = System.currentTimeMillis()
        val updated = caseEntity.copy(status = newStatus, lastUpdatedMillis = now)
        dao.updateCase(updated)
        dao.insertAction(
            CaseActionEntity(
                caseId = caseEntity.id,
                title = if (isArabic) "تحديث حالة القضية" else "Status Updated",
                detail = newStatus.uppercase(),
                actionType = "status",
                timestampMillis = now
            )
        )
    }

    suspend fun toggleEvidenceFlag(
        caseEntity: RecoveryCaseEntity,
        field: String,
        value: Boolean
    ) {
        val now = System.currentTimeMillis()
        val modified = when (field) {
            "email" -> caseEntity.copy(hasRegisteredEmail = value)
            "phone" -> caseEntity.copy(hasPhoneAccess = value)
            "id" -> caseEntity.copy(hasGovernmentIdReady = value)
            "2fa" -> caseEntity.copy(hasTwoFactorBackup = value)
            else -> caseEntity
        }
        val assessed = aiRepository.assessCase(modified)
        dao.updateCase(
            modified.copy(
                completenessScore = assessed.completenessScore,
                lastUpdatedMillis = now
            )
        )
    }

    suspend fun updateCaseReminder(caseEntity: RecoveryCaseEntity, daysFromNow: Int, isArabic: Boolean) {
        val now = System.currentTimeMillis()
        val newReminder = now + TimeUnit.DAYS.toMillis(daysFromNow.toLong())
        dao.updateCase(caseEntity.copy(reminderAtMillis = newReminder, lastUpdatedMillis = now))
        dao.insertAction(
            CaseActionEntity(
                caseId = caseEntity.id,
                title = if (isArabic) "تحديث التذكير" else "Reminder Updated",
                detail = if (isArabic) "موعد المتابعة بعد $daysFromNow أيام" else "Follow-up set in $daysFromNow days",
                actionType = "reminder",
                timestampMillis = now
            )
        )
    }

    suspend fun logCaseAction(caseId: Long, title: String, detail: String) {
        dao.insertAction(
            CaseActionEntity(
                caseId = caseId,
                title = title.trim(),
                detail = detail.trim(),
                actionType = "note",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCase(caseEntity: RecoveryCaseEntity) = dao.deleteCase(caseEntity)

    suspend fun saveAppeal(entity: AppealEntity): Long = dao.insertAppeal(entity)
    suspend fun deleteAppeal(id: Long) = dao.deleteAppealById(id)

    suspend fun saveChatMessage(
        role: String,
        content: String,
        attachedImageUri: String? = null,
        linkedCaseCode: String? = null,
        isSampleAi: Boolean = false
    ) {
        dao.insertChatMessage(
            ChatMessageEntity(
                role = role,
                content = content,
                attachedImageUri = attachedImageUri,
                linkedCaseCode = linkedCaseCode,
                isSampleAi = isSampleAi,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearChat() = dao.clearChat()

    suspend fun saveCyberScan(entity: CyberScanEntity) = dao.insertCyberScan(entity)

    suspend fun saveVisionScan(entity: VisionScanEntity) = dao.insertVisionScan(entity)
    suspend fun deleteVisionScan(id: Long) = dao.deleteVisionScanById(id)
}
