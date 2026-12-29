package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppealEntity
import com.example.data.local.AppPreferences
import com.example.data.local.CaseActionEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CyberScanEntity
import com.example.data.local.RecoveryCaseEntity
import com.example.data.local.UserPreferences
import com.example.data.local.VisionScanEntity
import com.example.data.model.AppealTone
import com.example.data.model.CaseAssessment
import com.example.data.model.CyberScanResult
import com.example.data.model.GeneratedAppeal
import com.example.data.model.IssueType
import com.example.data.model.ReplyAnalysis
import com.example.data.model.VisionAnalysisResult
import com.example.data.repository.AiRepository
import com.example.data.repository.RecoveryRepository
import com.example.data.util.CyberUrlAnalyzer
import com.example.data.util.PdfReportExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecoveryViewModel(
    private val repository: RecoveryRepository,
    private val aiRepository: AiRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = appPreferences.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val cases: StateFlow<List<RecoveryCaseEntity>> = repository.cases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActions: StateFlow<List<CaseActionEntity>> = repository.allActions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appeals: StateFlow<List<AppealEntity>> = repository.appeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cyberScans: StateFlow<List<CyberScanEntity>> = repository.cyberScans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visionScans: StateFlow<List<VisionScanEntity>> = repository.visionScans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Vision Lab transient state
    private val _isAnalyzingVision = MutableStateFlow(false)
    val isAnalyzingVision: StateFlow<Boolean> = _isAnalyzingVision.asStateFlow()

    private val _visionResult = MutableStateFlow<VisionAnalysisResult?>(null)
    val visionResult: StateFlow<VisionAnalysisResult?> = _visionResult.asStateFlow()

    // Appeal Factory transient state
    private val _isGeneratingAppeal = MutableStateFlow(false)
    val isGeneratingAppeal: StateFlow<Boolean> = _isGeneratingAppeal.asStateFlow()

    private val _generatedAppeal = MutableStateFlow<GeneratedAppeal?>(null)
    val generatedAppeal: StateFlow<GeneratedAppeal?> = _generatedAppeal.asStateFlow()

    private val _isAnalyzingReply = MutableStateFlow(false)
    val isAnalyzingReply: StateFlow<Boolean> = _isAnalyzingReply.asStateFlow()

    private val _replyAnalysis = MutableStateFlow<ReplyAnalysis?>(null)
    val replyAnalysis: StateFlow<ReplyAnalysis?> = _replyAnalysis.asStateFlow()

    // Cyber Shield transient state
    private val _latestCyberScan = MutableStateFlow<CyberScanResult?>(null)
    val latestCyberScan: StateFlow<CyberScanResult?> = _latestCyberScan.asStateFlow()

    // Chat transient state
    private val _isChatThinking = MutableStateFlow(false)
    val isChatThinking: StateFlow<Boolean> = _isChatThinking.asStateFlow()

    // Selected linked case for chat / appeal prefill
    private val _activeToolTab = MutableStateFlow(0) // 0=Vision, 1=Appeal, 2=Shield
    val activeToolTab: StateFlow<Int> = _activeToolTab.asStateFlow()

    private val _prefillAppealPlatform = MutableStateFlow<String?>(null)
    val prefillAppealPlatform: StateFlow<String?> = _prefillAppealPlatform.asStateFlow()

    private val _prefillAppealIssue = MutableStateFlow<IssueType?>(null)
    val prefillAppealIssue: StateFlow<IssueType?> = _prefillAppealIssue.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun logToastProxy(message: String) {
        _toastMessage.value = message
    }

    fun selectToolTab(index: Int) {
        _activeToolTab.value = index.coerceIn(0, 2)
    }

    fun handoffToAppeal(platformId: String, issueType: IssueType) {
        _prefillAppealPlatform.value = platformId
        _prefillAppealIssue.value = issueType
        _activeToolTab.value = 1
    }

    fun consumeAppealPrefill() {
        _prefillAppealPlatform.value = null
        _prefillAppealIssue.value = null
    }

    fun toggleTheme() {
        viewModelScope.launch {
            appPreferences.setDarkTheme(!preferences.value.isDarkTheme)
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (preferences.value.languageCode == "ar") "en" else "ar"
            appPreferences.setLanguage(next)
        }
    }

    fun setChatContextConsent(consented: Boolean) {
        viewModelScope.launch {
            appPreferences.setChatContextConsent(consented)
        }
    }

    fun assessCase(caseEntity: RecoveryCaseEntity): CaseAssessment = aiRepository.assessCase(caseEntity)

    fun createCase(
        platformId: String,
        accountHandle: String,
        issueType: IssueType,
        summary: String,
        hasEmail: Boolean,
        hasPhone: Boolean,
        hasId: Boolean,
        hasTwoFactor: Boolean,
        hasRejection: Boolean,
        rejectionText: String,
        reminderDays: Int,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val id = repository.createCase(
                platformId = platformId,
                accountHandle = accountHandle,
                issueType = issueType.id,
                summary = summary,
                hasEmail = hasEmail,
                hasPhone = hasPhone,
                hasId = hasId,
                hasTwoFactor = hasTwoFactor,
                hasRejection = hasRejection,
                rejectionText = rejectionText,
                reminderDays = reminderDays,
                isArabic = isArabic
            )
            _toastMessage.value = if (isArabic) "تم إنشاء ملف القضية بنجاح" else "Recovery case created"
            onCreated(id)
        }
    }

    fun updateCaseStatus(caseEntity: RecoveryCaseEntity, status: String) {
        viewModelScope.launch {
            repository.updateCaseStatus(caseEntity, status, preferences.value.languageCode == "ar")
        }
    }

    fun toggleEvidence(caseEntity: RecoveryCaseEntity, field: String, value: Boolean) {
        viewModelScope.launch {
            repository.toggleEvidenceFlag(caseEntity, field, value)
        }
    }

    fun setReminder(caseEntity: RecoveryCaseEntity, days: Int) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            repository.updateCaseReminder(caseEntity, days, isArabic)
            _toastMessage.value = if (isArabic) "تم تحديث موعد التذكير" else "Reminder updated"
        }
    }

    fun logAction(caseId: Long, title: String, detail: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.logCaseAction(caseId, title, detail)
            _toastMessage.value = if (preferences.value.languageCode == "ar") "تمت إضافة الإجراء للسجل" else "Action logged"
        }
    }

    fun deleteCase(caseEntity: RecoveryCaseEntity) {
        viewModelScope.launch {
            repository.deleteCase(caseEntity)
            _toastMessage.value = if (preferences.value.languageCode == "ar") "تم حذف القضية" else "Case deleted"
        }
    }

    fun analyzeScreenshot(imageUri: String, platformId: String, userNote: String) {
        viewModelScope.launch {
            _isAnalyzingVision.value = true
            _visionResult.value = null
            val isArabic = preferences.value.languageCode == "ar"
            val result = aiRepository.analyzeScreenshot(imageUri, platformId, userNote, isArabic)
            _visionResult.value = result
            repository.saveVisionScan(
                VisionScanEntity(
                    imageUri = imageUri,
                    platformId = result.platformId,
                    detectedIssueType = result.issueType.id,
                    extractedSnippet = result.extractedSnippet,
                    explanation = result.explanation,
                    recommendedAction = result.recommendedAction,
                    timestampMillis = System.currentTimeMillis()
                )
            )
            _isAnalyzingVision.value = false
        }
    }

    fun deleteVisionScan(id: Long) {
        viewModelScope.launch { repository.deleteVisionScan(id) }
    }

    fun generateAppeal(
        platformId: String,
        handle: String,
        issueType: IssueType,
        languageCode: String,
        tone: AppealTone,
        factualDetails: String,
        truthConfirmed: Boolean,
        linkedCaseId: Long? = null
    ) {
        viewModelScope.launch {
            _isGeneratingAppeal.value = true
            val result = aiRepository.generateAppeal(
                platformId = platformId,
                handle = handle,
                issueType = issueType,
                languageCode = languageCode,
                tone = tone,
                factualDetails = factualDetails,
                truthConfirmed = truthConfirmed
            )
            _generatedAppeal.value = result
            repository.saveAppeal(
                AppealEntity(
                    caseId = linkedCaseId,
                    platformId = platformId,
                    issueType = issueType.id,
                    languageCode = languageCode,
                    tone = tone.id,
                    subject = result.subject,
                    body = result.body,
                    truthConfirmed = truthConfirmed,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            _isGeneratingAppeal.value = false
        }
    }

    fun deleteAppeal(id: Long) {
        viewModelScope.launch { repository.deleteAppeal(id) }
    }

    fun analyzeSupportReply(platformId: String, replyText: String) {
        if (replyText.isBlank()) return
        viewModelScope.launch {
            _isAnalyzingReply.value = true
            val result = aiRepository.analyzeSupportReply(
                platformId = platformId,
                replyText = replyText,
                isArabic = preferences.value.languageCode == "ar"
            )
            _replyAnalysis.value = result
            _isAnalyzingReply.value = false
        }
    }

    fun scanUrl(url: String) {
        val result = CyberUrlAnalyzer.analyze(url)
        _latestCyberScan.value = result
        if (url.isNotBlank()) {
            viewModelScope.launch {
                val isArabic = preferences.value.languageCode == "ar"
                repository.saveCyberScan(
                    CyberScanEntity(
                        inputUrl = result.inputUrl,
                        host = result.normalizedHost,
                        riskScore = result.riskScore,
                        verdict = result.verdict,
                        matchedPlatform = result.matchedPlatformId,
                        findingsSummary = result.findings.joinToString(" • ") {
                            if (isArabic) it.titleAr else it.titleEn
                        },
                        timestampMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun sendChat(text: String, attachedImageUri: String?, linkedCase: RecoveryCaseEntity?) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() && attachedImageUri == null) return
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val consentedCase = if (preferences.value.allowChatCaseContext) linkedCase else null
            repository.saveChatMessage(
                role = "user",
                content = trimmed.ifEmpty { if (isArabic) "أرفقت لقطة شاشة للتحليل" else "Attached a screenshot for review" },
                attachedImageUri = attachedImageUri,
                linkedCaseCode = consentedCase?.caseCode,
                isSampleAi = false
            )
            _isChatThinking.value = true
            val reply = aiRepository.sendChatMessage(
                message = trimmed,
                attachedImageUri = attachedImageUri,
                linkedCase = consentedCase,
                isArabic = isArabic
            )
            repository.saveChatMessage(
                role = "assistant",
                content = reply,
                attachedImageUri = null,
                linkedCaseCode = consentedCase?.caseCode,
                isSampleAi = true
            )
            _isChatThinking.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch { repository.clearChat() }
    }

    fun exportPdfReport(context: Context, caseEntity: RecoveryCaseEntity) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val caseActions = allActions.value.filter { it.caseId == caseEntity.id }
            val caseAppeals = appeals.value.filter { it.caseId == caseEntity.id || it.platformId == caseEntity.platformId }
            val assessment = aiRepository.assessCase(caseEntity)
            val result = PdfReportExporter.generateAndShare(
                context = context,
                caseEntity = caseEntity,
                actions = caseActions,
                appeals = caseAppeals,
                assessment = assessment,
                isArabic = isArabic
            )
            _toastMessage.value = if (result.isSuccess) {
                if (isArabic) "تم إنشاء تقرير PDF وجاهز للمشاركة" else "PDF dossier ready to share"
            } else {
                if (isArabic) "تعذّر إنشاء التقرير" else "Failed to export PDF"
            }
        }
    }

    class Factory(
        private val repository: RecoveryRepository,
        private val aiRepository: AiRepository,
        private val preferences: AppPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RecoveryViewModel(repository, aiRepository, preferences) as T
        }
    }
}
