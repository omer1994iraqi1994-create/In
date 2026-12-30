package com.example.data.repository

import com.example.data.local.AppealEntity
import com.example.data.local.AutomationRuleEntity
import com.example.data.local.CaseActionEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CyberScanEntity
import com.example.data.local.RecoveryCaseEntity
import com.example.data.local.RecoveryDao
import com.example.data.local.SecurityAlertEntity
import com.example.data.local.UserMemoryEntity
import com.example.data.local.VaultFileEntity
import com.example.data.local.VisionScanEntity
import com.example.data.work.TitanAutomationWorker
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
    val vaultFiles: Flow<List<VaultFileEntity>> = dao.observeVaultFiles()
    val securityAlerts: Flow<List<SecurityAlertEntity>> = dao.observeSecurityAlerts()
    val automationRules: Flow<List<AutomationRuleEntity>> = dao.observeAutomationRules()
    val userMemories: Flow<List<UserMemoryEntity>> = dao.observeUserMemories()

    suspend fun ensureDefaultAutomationRules() {
        dao.seedAutomationRules(
            listOf(
                AutomationRuleEntity(
                    id = TitanAutomationWorker.RULE_DUPLICATE_AUDIT,
                    nameAr = "فحص الملفات المكررة التلقائي",
                    nameEn = "Scheduled Duplicate Audit",
                    descriptionAr = "يقارن بصمات SHA-256 للملفات المفهرسة ويكتشف النسخ المكررة.",
                    descriptionEn = "Compares SHA-256 hashes of indexed files to identify exact duplicates.",
                    intervalHours = 24,
                    isEnabled = false,
                    lastRunMillis = 0L,
                    lastResultSummary = ""
                ),
                AutomationRuleEntity(
                    id = TitanAutomationWorker.RULE_BACKUP_REMINDER,
                    nameAr = "تذكير النسخ الاحتياطي ومتابعة الحالات",
                    nameEn = "Backup & Case Follow-Up Check",
                    descriptionAr = "ينبّهك عند استحقاق موعد متابعة قضية أو مراجعة النسخ الاحتياطية.",
                    descriptionEn = "Alerts you when recovery cases reach their follow-up reminder date.",
                    intervalHours = 12,
                    isEnabled = false,
                    lastRunMillis = 0L,
                    lastResultSummary = ""
                ),
                AutomationRuleEntity(
                    id = TitanAutomationWorker.RULE_INTEGRITY_CHECK,
                    nameAr = "فحص سلامة الملفات (SHA-256)",
                    nameEn = "SHA-256 Integrity Verification",
                    descriptionAr = "يعيد حساب البصمة الرقمية للملفات للتأكد من عدم تعديلها أو تلفها.",
                    descriptionEn = "Recalculates file hashes to detect corruption or tampering.",
                    intervalHours = 48,
                    isEnabled = false,
                    lastRunMillis = 0L,
                    lastResultSummary = ""
                )
            )
        )
    }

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

    suspend fun restoreBackup(cases: List<RecoveryCaseEntity>, appeals: List<AppealEntity>) {
        cases.forEach { dao.insertCase(it) }
        appeals.forEach { dao.insertAppeal(it) }
    }

    suspend fun updateCaseStatus(caseEntity: RecoveryCaseEntity, newStatus: String, isArabic: Boolean) {
        val now = System.currentTimeMillis()
        dao.updateCase(caseEntity.copy(status = newStatus, lastUpdatedMillis = now))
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

    suspend fun toggleEvidenceFlag(caseEntity: RecoveryCaseEntity, field: String, value: Boolean) {
        val now = System.currentTimeMillis()
        val modified = when (field) {
            "email" -> caseEntity.copy(hasRegisteredEmail = value)
            "phone" -> caseEntity.copy(hasPhoneAccess = value)
            "id" -> caseEntity.copy(hasGovernmentIdReady = value)
            "2fa" -> caseEntity.copy(hasTwoFactorBackup = value)
            else -> caseEntity
        }
        val assessed = aiRepository.assessCase(modified)
        dao.updateCase(modified.copy(completenessScore = assessed.completenessScore, lastUpdatedMillis = now))
    }

    suspend fun updateCaseReminder(caseEntity: RecoveryCaseEntity, daysFromNow: Int, isArabic: Boolean) {
        val now = System.currentTimeMillis()
        dao.updateCase(caseEntity.copy(reminderAtMillis = now + TimeUnit.DAYS.toMillis(daysFromNow.toLong()), lastUpdatedMillis = now))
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

    // Vault Files
    suspend fun replaceVaultIndex(files: List<VaultFileEntity>) {
        dao.clearVaultFiles()
        if (files.isNotEmpty()) dao.insertVaultFiles(files)
    }

    suspend fun updateVaultFile(file: VaultFileEntity) = dao.updateVaultFile(file)
    suspend fun deleteVaultFile(id: Long) = dao.deleteVaultFileById(id)

    // Security Alerts
    suspend fun logSecurityAlert(source: String, severity: String, title: String, detail: String) {
        dao.insertSecurityAlert(
            SecurityAlertEntity(
                source = source,
                severity = severity,
                title = title,
                detail = detail,
                isResolved = false,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun resolveAlert(id: Long, resolved: Boolean) = dao.setSecurityAlertResolved(id, resolved)
    suspend fun deleteAlert(id: Long) = dao.deleteSecurityAlertById(id)

    // Automation Rules
    suspend fun setRuleEnabled(id: String, enabled: Boolean) = dao.setAutomationRuleEnabled(id, enabled)

    // User Memories
    suspend fun getEnabledMemories(): List<UserMemoryEntity> = dao.getEnabledMemoriesSnapshot()
    suspend fun saveMemory(key: String, value: String) {
        dao.insertUserMemory(
            UserMemoryEntity(
                memoryKey = key.trim(),
                memoryValue = value.trim(),
                isEnabled = true,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setMemoryEnabled(id: Long, enabled: Boolean) = dao.setUserMemoryEnabled(id, enabled)
    suspend fun deleteMemory(id: Long) = dao.deleteUserMemoryById(id)
}
