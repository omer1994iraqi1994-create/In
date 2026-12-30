package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppealEntity
import com.example.data.local.AppPreferences
import com.example.data.local.AutomationRuleEntity
import com.example.data.local.CaseActionEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CyberScanEntity
import com.example.data.local.RecoveryCaseEntity
import com.example.data.local.SecurityAlertEntity
import com.example.data.local.UserMemoryEntity
import com.example.data.local.UserPreferences
import com.example.data.local.VaultFileEntity
import com.example.data.local.VisionScanEntity
import com.example.data.ml.ImageComparisonResult
import com.example.data.ml.OnDeviceVisionEngine
import com.example.data.ml.RealVisionAnalysis
import com.example.data.model.AppealTone
import com.example.data.model.CaseAssessment
import com.example.data.model.CyberScanResult
import com.example.data.model.GeneratedAppeal
import com.example.data.model.IssueType
import com.example.data.model.ReplyAnalysis
import com.example.data.model.VisionAnalysisResult
import com.example.data.remote.ProviderApiClient
import com.example.data.remote.RemoteAiRequest
import com.example.data.repository.AiRepository
import com.example.data.repository.RecoveryRepository
import com.example.data.util.CyberUrlAnalyzer
import com.example.data.util.DuplicateGroup
import com.example.data.util.ExportEngine
import com.example.data.util.FileRiskAssessment
import com.example.data.util.PdfReportExporter
import com.example.data.util.QuantumFileEngine
import com.example.data.util.ScamMessageAnalyzer
import com.example.data.util.ScamMessageReport
import com.example.data.util.SocialExportAnalyzer
import com.example.data.util.SocialExportReport
import com.example.data.util.SystemHealthInspector
import com.example.data.util.SystemHealthSnapshot
import com.example.data.work.TitanAutomationWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class RecoveryViewModel(
    application: Application,
    private val repository: RecoveryRepository,
    private val aiRepository: AiRepository,
    private val appPreferences: AppPreferences
) : AndroidViewModel(application) {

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

    val vaultFiles: StateFlow<List<VaultFileEntity>> = repository.vaultFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val duplicateGroups: StateFlow<List<DuplicateGroup>> = repository.vaultFiles
        .map { QuantumFileEngine.findExactDuplicates(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val securityAlerts: StateFlow<List<SecurityAlertEntity>> = repository.securityAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val automationRules: StateFlow<List<AutomationRuleEntity>> = repository.automationRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userMemories: StateFlow<List<UserMemoryEntity>> = repository.userMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _systemHealth = MutableStateFlow(SystemHealthInspector.inspect(application))
    val systemHealth: StateFlow<SystemHealthSnapshot> = _systemHealth.asStateFlow()

    // Vision Lab transient state (ML Kit + dHash + Enhance)
    private val _isAnalyzingVision = MutableStateFlow(false)
    val isAnalyzingVision: StateFlow<Boolean> = _isAnalyzingVision.asStateFlow()

    private val _visionResult = MutableStateFlow<VisionAnalysisResult?>(null)
    val visionResult: StateFlow<VisionAnalysisResult?> = _visionResult.asStateFlow()

    private val _realVisionData = MutableStateFlow<RealVisionAnalysis?>(null)
    val realVisionData: StateFlow<RealVisionAnalysis?> = _realVisionData.asStateFlow()

    private val _comparisonResult = MutableStateFlow<ImageComparisonResult?>(null)
    val comparisonResult: StateFlow<ImageComparisonResult?> = _comparisonResult.asStateFlow()

    private val _enhancedImageFile = MutableStateFlow<File?>(null)
    val enhancedImageFile: StateFlow<File?> = _enhancedImageFile.asStateFlow()

    // Appeal Factory + Social Export Analyzer
    private val _isGeneratingAppeal = MutableStateFlow(false)
    val isGeneratingAppeal: StateFlow<Boolean> = _isGeneratingAppeal.asStateFlow()

    private val _generatedAppeal = MutableStateFlow<GeneratedAppeal?>(null)
    val generatedAppeal: StateFlow<GeneratedAppeal?> = _generatedAppeal.asStateFlow()

    private val _isAnalyzingReply = MutableStateFlow(false)
    val isAnalyzingReply: StateFlow<Boolean> = _isAnalyzingReply.asStateFlow()

    private val _replyAnalysis = MutableStateFlow<ReplyAnalysis?>(null)
    val replyAnalysis: StateFlow<ReplyAnalysis?> = _replyAnalysis.asStateFlow()

    private val _socialExportReport = MutableStateFlow<SocialExportReport?>(null)
    val socialExportReport: StateFlow<SocialExportReport?> = _socialExportReport.asStateFlow()

    // Cyber Defense
    private val _latestCyberScan = MutableStateFlow<CyberScanResult?>(null)
    val latestCyberScan: StateFlow<CyberScanResult?> = _latestCyberScan.asStateFlow()

    private val _scamReport = MutableStateFlow<ScamMessageReport?>(null)
    val scamReport: StateFlow<ScamMessageReport?> = _scamReport.asStateFlow()

    private val _fileRiskResult = MutableStateFlow<FileRiskAssessment?>(null)
    val fileRiskResult: StateFlow<FileRiskAssessment?> = _fileRiskResult.asStateFlow()

    // Vault scanning state
    private val _isScanningVault = MutableStateFlow(false)
    val isScanningVault: StateFlow<Boolean> = _isScanningVault.asStateFlow()

    private val _providerStatusText = MutableStateFlow<String?>(null)
    val providerStatusText: StateFlow<String?> = _providerStatusText.asStateFlow()

    // Chat transient state
    private val _isChatThinking = MutableStateFlow(false)
    val isChatThinking: StateFlow<Boolean> = _isChatThinking.asStateFlow()

    // Tab navigation state
    private val _activeToolTab = MutableStateFlow(0)
    val activeToolTab: StateFlow<Int> = _activeToolTab.asStateFlow()

    private val _prefillAppealPlatform = MutableStateFlow<String?>(null)
    val prefillAppealPlatform: StateFlow<String?> = _prefillAppealPlatform.asStateFlow()

    private val _prefillAppealIssue = MutableStateFlow<IssueType?>(null)
    val prefillAppealIssue: StateFlow<IssueType?> = _prefillAppealIssue.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultAutomationRules()
        }
    }

    fun refreshSystemHealth() {
        _systemHealth.value = SystemHealthInspector.inspect(getApplication())
    }

    fun clearToast() { _toastMessage.value = null }
    fun logToastProxy(message: String) { _toastMessage.value = message }
    fun selectToolTab(index: Int) { _activeToolTab.value = index.coerceIn(0, 2) }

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
        viewModelScope.launch { appPreferences.setDarkTheme(!preferences.value.isDarkTheme) }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            appPreferences.setLanguage(if (preferences.value.languageCode == "ar") "en" else "ar")
        }
    }

    fun setChatContextConsent(consented: Boolean) {
        viewModelScope.launch { appPreferences.setChatContextConsent(consented) }
    }

    fun saveSituationTriage(status: String, platformId: String, deadlineMillis: Long) {
        viewModelScope.launch {
            appPreferences.saveSituationTriage(status, platformId, deadlineMillis)
            val isArabic = preferences.value.languageCode == "ar"
            _toastMessage.value = if (isArabic) "تم حفظ وضعك والعدّاد بنجاح" else "Situation & deadline saved"
        }
    }

    fun clearSituationTriage() {
        viewModelScope.launch { appPreferences.clearSituationTriage() }
    }

    fun saveProviderConfig(mode: String, httpsUrl: String) {
        val isArabic = preferences.value.languageCode == "ar"
        if (mode == "CUSTOM_HTTPS_BACKEND" && !httpsUrl.trim().startsWith("https://", ignoreCase = true)) {
            _toastMessage.value = if (isArabic) "يُسمح فقط بروابط HTTPS الآمنة" else "Only HTTPS endpoints are permitted"
            return
        }
        viewModelScope.launch {
            appPreferences.setAiProviderConfig(mode, httpsUrl)
            _toastMessage.value = if (isArabic) "تم حفظ إعداد مزود الذكاء الاصطناعي" else "AI provider settings saved"
        }
    }

    fun testProviderConnection(httpsUrl: String) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val serviceRes = ProviderApiClient.buildService(httpsUrl)
            val service = serviceRes.getOrElse {
                _providerStatusText.value = it.localizedMessage ?: "Invalid HTTPS URL"
                return@launch
            }
            val result = withContext(Dispatchers.IO) { runCatching { service.checkHealth() } }
            _providerStatusText.value = result.fold(
                onSuccess = { if (isArabic) "متصل بنجاح: ${it.status}" else "Connected: ${it.status}" },
                onFailure = {
                    if (isArabic) "تعذّر الاتصال: ${it.localizedMessage}" else "Unreachable: ${it.localizedMessage}"
                }
            )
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
                platformId, accountHandle, issueType.id, summary,
                hasEmail, hasPhone, hasId, hasTwoFactor,
                hasRejection, rejectionText, reminderDays, isArabic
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
        viewModelScope.launch { repository.toggleEvidenceFlag(caseEntity, field, value) }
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

    // --- Real ML Kit Vision Engine ---
    fun analyzeScreenshot(imageUri: String, platformId: String, userNote: String) {
        viewModelScope.launch {
            _isAnalyzingVision.value = true
            _visionResult.value = null
            _realVisionData.value = null
            val isArabic = preferences.value.languageCode == "ar"

            val realMl = if (imageUri.startsWith("content://") || imageUri.startsWith("file://")) {
                OnDeviceVisionEngine.analyzeImageUri(getApplication(), Uri.parse(imageUri))
            } else null
            _realVisionData.value = realMl

            val combinedNote = buildString {
                if (userNote.isNotBlank()) append(userNote)
                if (realMl != null && realMl.extractedText.isNotBlank()) {
                    if (isNotEmpty()) append(" | ")
                    append("OCR: ${realMl.extractedText.take(400)}")
                }
            }

            val result = aiRepository.analyzeScreenshot(imageUri, platformId, combinedNote, isArabic)
            val enhancedSnippet = if (realMl != null && realMl.extractedText.isNotBlank()) {
                (if (isArabic) "النص المستخرج فعلياً (ML Kit OCR):\n" else "Real Extracted Text (ML Kit OCR):\n") +
                    realMl.extractedText.take(600)
            } else {
                result.extractedSnippet
            }

            val finalResult = result.copy(
                extractedSnippet = enhancedSnippet,
                confidenceNote = if (realMl?.mlKitSucceeded == true) {
                    if (isArabic) "ML Kit محلي حقيقي + تصنيف تجريبي" else "Real On-Device ML Kit + Sample Classification"
                } else result.confidenceNote
            )
            _visionResult.value = finalResult
            repository.saveVisionScan(
                VisionScanEntity(
                    imageUri = imageUri,
                    platformId = finalResult.platformId,
                    detectedIssueType = finalResult.issueType.id,
                    extractedSnippet = finalResult.extractedSnippet,
                    explanation = finalResult.explanation,
                    recommendedAction = finalResult.recommendedAction,
                    timestampMillis = System.currentTimeMillis()
                )
            )
            _isAnalyzingVision.value = false
        }
    }

    fun compareTwoImages(uriA: Uri, uriB: Uri) {
        viewModelScope.launch {
            val res = OnDeviceVisionEngine.compareImages(
                getApplication(), uriA, uriB, preferences.value.languageCode == "ar"
            )
            _comparisonResult.value = res
            if (res == null) {
                _toastMessage.value = if (preferences.value.languageCode == "ar") "تعذّرت مقارنة الصور" else "Failed to compare images"
            }
        }
    }

    fun enhanceImage(uri: Uri) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val result = OnDeviceVisionEngine.enhanceImageForDocumentReadability(getApplication(), uri)
            result.fold(
                onSuccess = {
                    _enhancedImageFile.value = it
                    _toastMessage.value = if (isArabic) "تم تحسين وضوح المستند وحفظه للمشاركة" else "Document enhanced & ready to share"
                },
                onFailure = {
                    _toastMessage.value = if (isArabic) "فشل تحسين الصورة" else "Image enhancement failed"
                }
            )
        }
    }

    fun deleteVisionScan(id: Long) {
        viewModelScope.launch { repository.deleteVisionScan(id) }
    }

    // --- Appeal Factory & Social Export Analyzer ---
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
            val result = aiRepository.generateAppeal(platformId, handle, issueType, languageCode, tone, factualDetails, truthConfirmed)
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
            _replyAnalysis.value = aiRepository.analyzeSupportReply(
                platformId, replyText, preferences.value.languageCode == "ar"
            )
            _isAnalyzingReply.value = false
        }
    }

    fun analyzeSocialExportUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val readResult = withContext(Dispatchers.IO) {
                runCatching {
                    val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    val name = uri.lastPathSegment?.substringAfterLast('/') ?: "export.txt"
                    SocialExportAnalyzer.analyzeTextExport(name, content)
                }
            }
            readResult.fold(
                onSuccess = { report ->
                    _socialExportReport.value = report
                    if (report.suspiciousLinks.isNotEmpty() || report.scamScore >= 55) {
                        repository.logSecurityAlert(
                            source = "SOCIAL_EXPORT",
                            severity = if (report.scamScore >= 55) "HIGH" else "MEDIUM",
                            title = if (isArabic) "روابط أو مخاطر في ملف البيانات المصدّرة" else "Suspicious items in exported chat",
                            detail = if (isArabic) report.summaryAr else report.summaryEn
                        )
                    }
                    _toastMessage.value = if (isArabic) "تم تحليل الملف المصدّر محلياً" else "Exported file analyzed locally"
                },
                onFailure = {
                    _toastMessage.value = if (isArabic) "تعذّرت قراءة الملف (استخدم .txt أو .json)" else "Unable to read file (.txt or .json)"
                }
            )
        }
    }

    // --- Cyber Defense ---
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
                        findingsSummary = result.findings.joinToString(" • ") { if (isArabic) it.titleAr else it.titleEn },
                        timestampMillis = System.currentTimeMillis()
                    )
                )
                if (result.verdict == "DANGEROUS") {
                    repository.logSecurityAlert(
                        source = "URL_SCAN",
                        severity = "HIGH",
                        title = if (isArabic) "رابط تصيد خطر: ${result.normalizedHost}" else "Phishing link detected: ${result.normalizedHost}",
                        detail = if (isArabic) result.adviceAr else result.adviceEn
                    )
                }
            }
        }
    }

    fun scanScamMessage(text: String) {
        if (text.isBlank()) return
        val report = ScamMessageAnalyzer.analyze(text)
        _scamReport.value = report
        viewModelScope.launch {
            if (report.verdict == "SCAM_ALERT" || report.verdict == "SUSPICIOUS") {
                val isArabic = preferences.value.languageCode == "ar"
                repository.logSecurityAlert(
                    source = "SCAM_MSG",
                    severity = if (report.verdict == "SCAM_ALERT") "HIGH" else "MEDIUM",
                    title = if (isArabic) "رسالة احتيال محتملة (${report.riskScore}/100)" else "Potential scam message (${report.riskScore}/100)",
                    detail = (if (isArabic) report.indicatorsAr else report.indicatorsEn).firstOrNull().orEmpty()
                )
            }
        }
    }

    fun inspectFileRisk(uri: Uri) {
        viewModelScope.launch {
            val res = QuantumFileEngine.inspectSingleFile(getApplication(), uri)
            _fileRiskResult.value = res
            if (res.riskLevel == "HIGH" || res.riskLevel == "WARN") {
                val isArabic = preferences.value.languageCode == "ar"
                repository.logSecurityAlert(
                    source = "FILE_RISK",
                    severity = if (res.riskLevel == "HIGH") "HIGH" else "MEDIUM",
                    title = if (isArabic) "تنبيه ملف مشبوه: ${res.fileName}" else "Suspicious file: ${res.fileName}",
                    detail = (if (isArabic) res.findingsAr else res.findingsEn).firstOrNull().orEmpty()
                )
            }
        }
    }

    fun resolveAlert(id: Long, resolved: Boolean) {
        viewModelScope.launch { repository.resolveAlert(id, resolved) }
    }

    fun deleteAlert(id: Long) {
        viewModelScope.launch { repository.deleteAlert(id) }
    }

    // --- Quantum Recovery Vault & Backups ---
    fun scanAuthorizedFolder(treeUri: Uri) {
        viewModelScope.launch {
            _isScanningVault.value = true
            val isArabic = preferences.value.languageCode == "ar"
            val summary = QuantumFileEngine.scanDirectoryTree(getApplication(), treeUri)
            repository.replaceVaultIndex(summary.scannedFiles)
            if (summary.riskyFiles > 0) {
                repository.logSecurityAlert(
                    source = "FILE_RISK",
                    severity = "MEDIUM",
                    title = if (isArabic) "تم رصد ${summary.riskyFiles} ملف يحتاج مراجعة" else "${summary.riskyFiles} file(s) flagged during vault scan",
                    detail = "Total scanned: ${summary.scannedFiles.size} (${QuantumFileEngine.formatBytes(summary.totalBytes)})"
                )
            }
            _isScanningVault.value = false
            refreshSystemHealth()
            _toastMessage.value = if (isArabic) {
                "تم فهرسة ${summary.scannedFiles.size} ملفاً فعلياً"
            } else {
                "Indexed ${summary.scannedFiles.size} files"
            }
        }
    }

    fun reVerifyFile(file: VaultFileEntity) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val status = QuantumFileEngine.verifyFileIntegrity(getApplication(), file)
            repository.updateVaultFile(file.copy(integrityStatus = status))
            _toastMessage.value = if (isArabic) "نتيجة فحص السلامة: $status" else "Integrity status: $status"
        }
    }

    fun deleteIndexedFile(id: Long) {
        viewModelScope.launch { repository.deleteVaultFile(id) }
    }

    fun exportVaultBackupJson(context: Context, targetUri: Uri) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    val json = QuantumFileEngine.buildVaultBackupJson(cases.value, appeals.value, vaultFiles.value)
                    context.contentResolver.openOutputStream(targetUri)?.bufferedWriter()?.use { it.write(json) }
                        ?: error("Could not open backup output stream")
                }
            }
            _toastMessage.value = if (res.isSuccess) {
                if (isArabic) "تم حفظ النسخة الاحتياطية JSON بنجاح" else "JSON backup exported successfully"
            } else {
                if (isArabic) "تعذّر حفظ النسخة الاحتياطية" else "Backup export failed"
            }
        }
    }

    fun restoreVaultBackupJson(context: Context, sourceUri: Uri) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    val json = context.contentResolver.openInputStream(sourceUri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Empty backup file")
                    QuantumFileEngine.parseBackupCases(json)
                }
            }
            res.fold(
                onSuccess = { (restoredCases, restoredAppeals) ->
                    repository.restoreBackup(restoredCases, restoredAppeals)
                    _toastMessage.value = if (isArabic) {
                        "تمت استعادة ${restoredCases.size} حالة و ${restoredAppeals.size} اعتراض"
                    } else {
                        "Restored ${restoredCases.size} cases & ${restoredAppeals.size} appeals"
                    }
                },
                onFailure = {
                    _toastMessage.value = if (isArabic) "ملف النسخة الاحتياطية غير صالح" else "Invalid backup JSON file"
                }
            )
        }
    }

    // --- Automation Rules (WorkManager) ---
    fun toggleAutomationRule(rule: AutomationRuleEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.setRuleEnabled(rule.id, enabled)
            if (enabled) {
                TitanAutomationWorker.schedulePeriodic(getApplication(), rule.id, rule.intervalHours)
            } else {
                TitanAutomationWorker.cancelPeriodic(getApplication(), rule.id)
            }
        }
    }

    fun runAutomationNow(ruleId: String) {
        TitanAutomationWorker.runNow(getApplication(), ruleId)
        val isArabic = preferences.value.languageCode == "ar"
        _toastMessage.value = if (isArabic) "تم تشغيل المهمة في الخلفية عبر WorkManager" else "WorkManager audit queued"
    }

    // --- User-Controlled AI Memories ---
    fun addMemory(key: String, value: String) {
        if (key.isBlank() || value.isBlank()) return
        viewModelScope.launch { repository.saveMemory(key, value) }
    }

    fun toggleMemory(id: Long, enabled: Boolean) {
        viewModelScope.launch { repository.setMemoryEnabled(id, enabled) }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch { repository.deleteMemory(id) }
    }

    // --- Chat with ML Kit OCR + User Memories + Optional HTTPS Backend ---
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

            // Real on-device ML Kit OCR when user attaches an image!
            val ocrSnippet = if (attachedImageUri != null &&
                (attachedImageUri.startsWith("content://") || attachedImageUri.startsWith("file://"))
            ) {
                val res = OnDeviceVisionEngine.analyzeImageUri(getApplication(), Uri.parse(attachedImageUri))
                if (res.extractedText.isNotBlank()) res.extractedText.take(350) else null
            } else null

            val memories = repository.getEnabledMemories()
            val memoryContext = if (memories.isNotEmpty()) {
                memories.joinToString(" | ") { "${it.memoryKey}: ${it.memoryValue}" }
            } else null

            val promptAugmented = buildString {
                append(trimmed)
                if (!ocrSnippet.isNullOrBlank()) {
                    append("\n[OCR Extracted]: $ocrSnippet")
                }
            }

            // Optional user-configured HTTPS backend
            val prefs = preferences.value
            val reply = if (prefs.aiProviderMode == "CUSTOM_HTTPS_BACKEND" && prefs.customBackendUrl.startsWith("https://")) {
                val remoteAttempt = withContext(Dispatchers.IO) {
                    ProviderApiClient.buildService(prefs.customBackendUrl).mapCatching { svc ->
                        svc.analyze(
                            RemoteAiRequest(
                                task = "chat",
                                prompt = promptAugmented,
                                language = prefs.languageCode,
                                contextSummary = listOfNotNull(consentedCase?.caseCode, memoryContext).joinToString(" • ").ifBlank { null }
                            )
                        ).reply
                    }
                }
                remoteAttempt.getOrElse { err ->
                    val fallback = aiRepository.sendChatMessage(promptAugmented, attachedImageUri, consentedCase, isArabic)
                    val note = if (isArabic) "\n\n⚠️ تعذّر الاتصال بالخادم الخارجي (${err.localizedMessage}). تم استخدام المحرك المحلي."
                    else "\n\n⚠️ Custom HTTPS backend unavailable (${err.localizedMessage}). Fell back to local engine."
                    fallback + note
                }
            } else {
                val base = aiRepository.sendChatMessage(promptAugmented, attachedImageUri, consentedCase, isArabic)
                val ocrNote = if (!ocrSnippet.isNullOrBlank()) {
                    if (isArabic) "\n\n🔎 نص مستخرج فعلياً من الصورة (ML Kit OCR):\n\"$ocrSnippet\""
                    else "\n\n🔎 Real text extracted (ML Kit OCR):\n\"$ocrSnippet\""
                } else ""
                val memNote = if (!memoryContext.isNullOrBlank()) {
                    if (isArabic) "\n\n🧠 ذاكرة نشطة: $memoryContext" else "\n\n🧠 Active memory: $memoryContext"
                } else ""
                base + ocrNote + memNote
            }

            repository.saveChatMessage(
                role = "assistant",
                content = reply,
                attachedImageUri = null,
                linkedCaseCode = consentedCase?.caseCode,
                isSampleAi = prefs.aiProviderMode != "CUSTOM_HTTPS_BACKEND"
            )
            _isChatThinking.value = false
        }
    }

    fun clearChat() { viewModelScope.launch { repository.clearChat() } }

    // --- Real PDF / CSV / TXT Exports ---
    fun exportPdfReport(context: Context, caseEntity: RecoveryCaseEntity) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val caseActions = allActions.value.filter { it.caseId == caseEntity.id }
            val caseAppeals = appeals.value.filter { it.caseId == caseEntity.id || it.platformId == caseEntity.platformId }
            val assessment = aiRepository.assessCase(caseEntity)
            val result = PdfReportExporter.generateAndShare(context, caseEntity, caseActions, caseAppeals, assessment, isArabic)
            _toastMessage.value = if (result.isSuccess) {
                if (isArabic) "تم إنشاء تقرير PDF وجاهز للمشاركة" else "PDF dossier ready to share"
            } else if (isArabic) "تعذّر إنشاء التقرير" else "Failed to export PDF"
        }
    }

    fun exportCasesCsv(context: Context) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val file = ExportEngine.exportCasesCsv(context, cases.value).getOrNull()
            if (file != null) {
                ExportEngine.exportAndShareFile(context, file, "text/csv", if (isArabic) "تصدير CSV" else "Export CSV")
            } else {
                _toastMessage.value = if (isArabic) "فشل تصدير CSV" else "CSV export failed"
            }
        }
    }

    fun exportVaultCsv(context: Context) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val file = ExportEngine.exportVaultCsv(context, vaultFiles.value).getOrNull()
            if (file != null) {
                ExportEngine.exportAndShareFile(context, file, "text/csv", if (isArabic) "تصدير CSV" else "Export Vault CSV")
            }
        }
    }

    fun exportFullTxtReport(context: Context) {
        viewModelScope.launch {
            val isArabic = preferences.value.languageCode == "ar"
            val file = ExportEngine.exportFullReportTxt(
                context, cases.value, appeals.value, securityAlerts.value, vaultFiles.value
            ).getOrNull()
            if (file != null) {
                ExportEngine.exportAndShareFile(context, file, "text/plain", if (isArabic) "تصدير تقرير TXT" else "Export TXT Report")
            }
        }
    }

    class Factory(
        private val application: Application,
        private val repository: RecoveryRepository,
        private val aiRepository: AiRepository,
        private val preferences: AppPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RecoveryViewModel(application, repository, aiRepository, preferences) as T
        }
    }
}
