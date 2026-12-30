package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CaseActionEntity
import com.example.data.local.RecoveryCaseEntity
import com.example.data.model.CaseAssessment
import com.example.data.model.CaseStatus
import com.example.data.model.IssueType
import com.example.data.model.PlatformCatalog
import com.example.data.util.DateTimeUtils
import com.example.ui.components.CompletenessRing
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientGlowButton
import com.example.ui.components.LocalAppStrings
import com.example.ui.components.PlatformBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalInfinityColors

@Composable
fun CasesScreen(
    cases: List<RecoveryCaseEntity>,
    allActions: List<CaseActionEntity>,
    selectedCaseId: Long?,
    onSelectCase: (Long?) -> Unit,
    assessCase: (RecoveryCaseEntity) -> CaseAssessment,
    onCreateCaseRequested: () -> Unit,
    onUpdateStatus: (RecoveryCaseEntity, String) -> Unit,
    onToggleEvidence: (RecoveryCaseEntity, String, Boolean) -> Unit,
    onSetReminder: (RecoveryCaseEntity, Int) -> Unit,
    onLogAction: (Long, String, String) -> Unit,
    onExportPdf: (android.content.Context, RecoveryCaseEntity) -> Unit,
    onExportCasesCsv: (android.content.Context) -> Unit,
    onExportFullTxt: (android.content.Context) -> Unit,
    onDeleteCase: (RecoveryCaseEntity) -> Unit,
    onDraftAppeal: (String, IssueType) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isArabic = strings.isArabic

    val selectedCase = cases.firstOrNull { it.id == selectedCaseId }
    if (selectedCase != null) {
        BackHandler { onSelectCase(null) }
        CaseDetailView(
            caseEntity = selectedCase,
            actions = allActions.filter { it.caseId == selectedCase.id },
            assessment = assessCase(selectedCase),
            onBack = { onSelectCase(null) },
            onUpdateStatus = { status -> onUpdateStatus(selectedCase, status) },
            onToggleEvidence = { field, value -> onToggleEvidence(selectedCase, field, value) },
            onSetReminder = { days -> onSetReminder(selectedCase, days) },
            onLogAction = { title, detail -> onLogAction(selectedCase.id, title, detail) },
            onExportPdf = { ctx -> onExportPdf(ctx, selectedCase) },
            onDelete = {
                onDeleteCase(selectedCase)
                onSelectCase(null)
            },
            onDraftAppeal = {
                onDraftAppeal(selectedCase.platformId, IssueType.fromId(selectedCase.issueType))
            },
            modifier = modifier
        )
        return
    }

    var filterStatus by remember { mutableStateOf<String?>(null) }
    val filtered = if (filterStatus == null) cases else cases.filter { it.status == filterStatus }

    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = strings.casesTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isArabic) {
                        "إدارة عدة حسابات، سجل إجراءات زمني، تذكيرات متابعة، وتصدير تقارير PDF."
                    } else {
                        "Track multiple accounts, action timelines, reminders, and export PDF dossiers."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (cases.isNotEmpty()) {
                item {
                    val ctx = LocalContext.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onExportCasesCsv(ctx) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cases_export_csv_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "تصدير CSV" else "Export CSV")
                        }
                        OutlinedButton(
                            onClick = { onExportFullTxt(ctx) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cases_export_txt_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "تقرير TXT" else "Full TXT")
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filterStatus == null,
                                onClick = { filterStatus = null },
                                label = { Text(if (isArabic) "الكل (${cases.size})" else "All (${cases.size})") }
                            )
                        }
                        items(CaseStatus.entries) { status ->
                            FilterChip(
                                selected = filterStatus == status.id,
                                onClick = { filterStatus = status.id },
                                label = { Text(status.label(isArabic), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = strings.noCasesYet,
                        subtitle = if (isArabic) {
                            "اضغط «${strings.newCase}» لإنشاء ملف متابعة مستقل يحسب جاهزية الاسترداد ويبني خطة رسمية."
                        } else {
                            "Tap '${strings.newCase}' to create an independent recovery dossier with completeness intelligence."
                        },
                        ctaLabel = strings.createFirstCase,
                        onCta = onCreateCaseRequested
                    )
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    CompactCaseRow(caseEntity = item, onClick = { onSelectCase(item.id) })
                }
            }
        }

        FloatingActionButton(
            onClick = onCreateCaseRequested,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 92.dp)
                .testTag("cases_add_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.newCase)
        }
    }
}

@Composable
private fun CaseDetailView(
    caseEntity: RecoveryCaseEntity,
    actions: List<CaseActionEntity>,
    assessment: CaseAssessment,
    onBack: () -> Unit,
    onUpdateStatus: (String) -> Unit,
    onToggleEvidence: (String, Boolean) -> Unit,
    onSetReminder: (Int) -> Unit,
    onLogAction: (String, String) -> Unit,
    onExportPdf: (android.content.Context) -> Unit,
    onDelete: () -> Unit,
    onDraftAppeal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isArabic = strings.isArabic
    val infinity = LocalInfinityColors.current
    val context = LocalContext.current
    val platform = PlatformCatalog.byId(caseEntity.platformId)

    var newActionTitle by remember { mutableStateOf("") }
    var newActionDetail by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("case_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                }
                PlatformBadge(platform = platform, size = 38.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = caseEntity.accountHandle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${caseEntity.caseCode} • ${platform.shortName(isArabic)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("case_delete_button")) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = infinity.dangerRose)
                }
            }
        }

        // Export PDF + Draft Appeal Actions
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GradientGlowButton(
                    text = strings.exportPdf,
                    onClick = { onExportPdf(context) },
                    testTag = "case_export_pdf_button",
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    }
                )
                OutlinedButton(
                    onClick = onDraftAppeal,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("case_draft_appeal_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isArabic) "صياغة اعتراض" else "Draft Appeal")
                }
            }
        }

        // Recovery Intelligence 6-Question Card
        item {
            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CompletenessRing(percentage = assessment.completenessScore, size = 76.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "تقييم ذكاء الاسترداد" else "Recovery Intelligence",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) assessment.explanationAr else assessment.explanationEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                IntelBlock(
                    title = if (isArabic) "1) ما الذي حدث للحساب؟" else "1) What happened?",
                    body = if (isArabic) assessment.whatHappenedAr else assessment.whatHappenedEn
                )
                IntelBlock(
                    title = if (isArabic) "2) الإجراء الرسمي المناسب" else "2) Official action",
                    body = if (isArabic) assessment.officialActionAr else assessment.officialActionEn
                )
                IntelBlock(
                    title = if (isArabic) "3) الخطوة التالية الموصى بها" else "3) Next step",
                    body = if (isArabic) assessment.nextStepAr else assessment.nextStepEn
                )
                val missing = if (isArabic) assessment.missingInfoAr else assessment.missingInfoEn
                if (missing.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isArabic) "4) المعلومات الناقصة:" else "4) Missing information:",
                        style = MaterialTheme.typography.labelLarge,
                        color = infinity.warnAmber
                    )
                    missing.forEach { m ->
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = infinity.warnAmber, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(m, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                if (assessment.needsRejectionAnalysis) {
                    Spacer(Modifier.height(8.dp))
                    StatusPill(
                        text = if (isArabic) "توجد رسالة رفض تحتاج مراجعة" else "Rejection notice needs review",
                        tint = infinity.dangerRose
                    )
                }
            }
        }

        // Interactive Evidence Checklist
        item {
            GlassCard {
                Text(
                    text = if (isArabic) "المعلومات المتوفرة (حدّثها مباشرة)" else "Available Evidence Checklist",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                EvidenceRow(
                    label = if (isArabic) "وصول إلى البريد الإلكتروني المسجّل" else "Access to registered email",
                    checked = caseEntity.hasRegisteredEmail,
                    onCheckedChange = { onToggleEvidence("email", it) }
                )
                EvidenceRow(
                    label = if (isArabic) "وصول إلى رقم الهاتف المرتبط" else "Access to linked phone number",
                    checked = caseEntity.hasPhoneAccess,
                    onCheckedChange = { onToggleEvidence("phone", it) }
                )
                EvidenceRow(
                    label = if (isArabic) "وثيقة هوية رسمية جاهزة للتحقق الرسمي" else "Government ID ready for official flow",
                    checked = caseEntity.hasGovernmentIdReady,
                    onCheckedChange = { onToggleEvidence("id", it) }
                )
                EvidenceRow(
                    label = if (isArabic) "رموز استرداد المصادقة الثنائية (2FA)" else "2FA recovery backup codes",
                    checked = caseEntity.hasTwoFactorBackup,
                    onCheckedChange = { onToggleEvidence("2fa", it) }
                )
            }
        }

        // Case Status & Reminder
        item {
            GlassCard {
                Text(
                    text = if (isArabic) "حالة القضية" else "Case Status",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CaseStatus.entries) { st ->
                        FilterChip(
                            selected = caseEntity.status == st.id,
                            onClick = { onUpdateStatus(st.id) },
                            label = { Text(st.label(isArabic), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${if (isArabic) "التذكير:" else "Reminder:"} ${DateTimeUtils.relativeReminder(caseEntity.reminderAtMillis, isArabic)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(1, 3, 7, 14)) { d ->
                        FilterChip(
                            selected = false,
                            onClick = { onSetReminder(d) },
                            label = { Text(if (isArabic) "+$d يوم" else "+${d}d") }
                        )
                    }
                }
            }
        }

        // Action Timeline Logger
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timeline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "سجل الإجراءات والمتابعة (${actions.size})" else "Action Timeline (${actions.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = newActionTitle,
                    onValueChange = { newActionTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isArabic) "عنوان الإجراء (مثلاً: إرسال اعتراض رسمي)" else "Action title") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newActionDetail,
                    onValueChange = { newActionDetail = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isArabic) "ملاحظة أو رقم تذكرة (اختياري)" else "Details or ticket ID (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                GradientGlowButton(
                    text = if (isArabic) "إضافة إلى السجل" else "Log Action",
                    onClick = {
                        onLogAction(newActionTitle, newActionDetail)
                        newActionTitle = ""
                        newActionDetail = ""
                    },
                    enabled = newActionTitle.isNotBlank(),
                    testTag = "case_log_action_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                actions.forEach { act ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(act.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = infinity.safeGreen, modifier = Modifier.size(14.dp))
                            }
                            if (act.detail.isNotBlank()) {
                                Text(act.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = DateTimeUtils.formatDateTime(act.timestampMillis, isArabic),
                                style = MaterialTheme.typography.labelSmall,
                                color = infinity.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IntelBlock(title: String, body: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EvidenceRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun CreateCaseDialog(
    initialPlatformId: String = "instagram",
    initialIssueType: IssueType = IssueType.DISABLED,
    onDismiss: () -> Unit,
    onConfirm: (
        platformId: String,
        handle: String,
        issueType: IssueType,
        summary: String,
        hasEmail: Boolean,
        hasPhone: Boolean,
        hasId: Boolean,
        hasTwoFactor: Boolean,
        hasRejection: Boolean,
        rejectionText: String,
        reminderDays: Int
    ) -> Unit
) {
    val isArabic = LocalAppStrings.current.isArabic
    var platformId by remember(initialPlatformId) { mutableStateOf(initialPlatformId) }
    var issueType by remember(initialIssueType) { mutableStateOf(initialIssueType) }
    var handle by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var hasEmail by remember { mutableStateOf(true) }
    var hasPhone by remember { mutableStateOf(true) }
    var hasId by remember { mutableStateOf(false) }
    var has2fa by remember { mutableStateOf(false) }
    var hasRejection by remember { mutableStateOf(false) }
    var rejectionText by remember { mutableStateOf("") }
    var reminderDays by remember { mutableIntStateOf(3) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isArabic) "إنشاء قضية استرداد جديدة" else "New Recovery Case",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(if (isArabic) "المنصة" else "Platform", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PlatformCatalog.all, key = { it.id }) { p ->
                        FilterChip(
                            selected = platformId == p.id,
                            onClick = { platformId = p.id },
                            label = { Text(p.shortName(isArabic), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Text(if (isArabic) "نوع المشكلة" else "Issue Type", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(IssueType.entries) { issue ->
                        FilterChip(
                            selected = issueType == issue,
                            onClick = { issueType = issue },
                            label = { Text(issue.label(isArabic), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_case_handle_input"),
                    label = { Text(if (isArabic) "اسم المستخدم أو البريد/الرقم" else "Username / Email / Phone") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isArabic) "وصف مختصر للحالة" else "Short summary") },
                    minLines = 2
                )
                EvidenceRow(if (isArabic) "البريد المسجّل متاح" else "Email accessible", hasEmail) { hasEmail = it }
                EvidenceRow(if (isArabic) "الهاتف متاح" else "Phone accessible", hasPhone) { hasPhone = it }
                EvidenceRow(if (isArabic) "الهوية جاهزة للتحقق الرسمي" else "ID ready", hasId) { hasId = it }
                EvidenceRow(if (isArabic) "رموز 2FA محفوظة" else "2FA codes saved", has2fa) { has2fa = it }
                EvidenceRow(if (isArabic) "وصلتني رسالة رفض" else "Received rejection notice", hasRejection) { hasRejection = it }
                if (hasRejection) {
                    OutlinedTextField(
                        value = rejectionText,
                        onValueChange = { rejectionText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (isArabic) "نص رسالة الرفض" else "Rejection notice text") },
                        minLines = 2
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isArabic) "تذكير:" else "Remind:", style = MaterialTheme.typography.labelSmall)
                    listOf(1, 3, 7).forEach { d ->
                        FilterChip(
                            selected = reminderDays == d,
                            onClick = { reminderDays = d },
                            label = { Text(if (isArabic) "$d يوم" else "${d}d") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        platformId, handle, issueType, summary,
                        hasEmail, hasPhone, hasId, has2fa,
                        hasRejection, rejectionText, reminderDays
                    )
                },
                modifier = Modifier.testTag("dialog_create_case_confirm")
            ) {
                Text(if (isArabic) "إنشاء" else "Create", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isArabic) "إلغاء" else "Cancel")
            }
        }
    )
}
