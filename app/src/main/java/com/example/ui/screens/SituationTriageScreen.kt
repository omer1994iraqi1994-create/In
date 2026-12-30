package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IssueType
import com.example.data.model.PlatformCatalog
import com.example.data.model.SituationStatus
import com.example.data.model.SituationTriageEngine
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientGlowButton
import com.example.ui.components.LocalAppStrings
import com.example.ui.components.OfficialBoundaryBanner
import com.example.ui.components.PlatformBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalInfinityColors
import kotlinx.coroutines.delay

@Composable
fun SituationTriageScreen(
    savedStatusId: String,
    savedPlatformId: String,
    savedDeadlineMillis: Long,
    onSaveTriage: (status: String, platformId: String, deadlineMillis: Long) -> Unit,
    onClearTriage: () -> Unit,
    onBack: () -> Unit,
    onStartCase: (platformId: String, issueType: IssueType) -> Unit,
    onDraftAppeal: (platformId: String, issueType: IssueType) -> Unit,
    onOpenVisionLab: () -> Unit,
    onOpenScamDetector: () -> Unit,
    onOpenChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isArabic = LocalAppStrings.current.isArabic
    val infinity = LocalInfinityColors.current
    val uriHandler = LocalUriHandler.current

    var selectedStatus by remember(savedStatusId) {
        mutableStateOf(SituationStatus.fromId(savedStatusId) ?: SituationStatus.REVIEW_WITH_TIMER)
    }
    var selectedPlatformId by remember(savedPlatformId) {
        mutableStateOf(savedPlatformId.ifBlank { "instagram" })
    }
    var deadlineMillis by remember(savedDeadlineMillis) {
        mutableLongStateOf(savedDeadlineMillis)
    }
    var customDaysInput by remember { mutableStateOf("") }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // 3-question diagnostic helper state for UNKNOWN
    var qContactChanged by remember { mutableStateOf<Boolean?>(null) }
    var qSeesTimerOrError by remember { mutableStateOf<Boolean?>(null) }
    var qHasEmailAccess by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(selectedStatus, deadlineMillis) {
        if (selectedStatus == SituationStatus.REVIEW_WITH_TIMER && deadlineMillis > 0L) {
            while (true) {
                nowMillis = System.currentTimeMillis()
                delay(30_000L)
            }
        }
    }

    val activePlatform = PlatformCatalog.byId(selectedPlatformId)
    val countdown = remember(deadlineMillis, nowMillis) {
        SituationTriageEngine.computeCountdown(deadlineMillis, nowMillis)
    }
    val guidance = remember(selectedStatus, isArabic) {
        SituationTriageEngine.honestGuidance(selectedStatus, isArabic)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with Back Arrow
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("triage_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isArabic) "رجوع" else "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "شنو وضعك؟" else "What's Your Situation?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic) {
                            "اختر الحالة الأقرب لحسابك لتحصل على المسار الرسمي الصادق"
                        } else {
                            "Pick the closest status for honest, official next steps"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4 Status Options
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SituationOptionCard(
                    status = SituationStatus.REVIEW_WITH_TIMER,
                    selected = selectedStatus == SituationStatus.REVIEW_WITH_TIMER,
                    icon = Icons.Rounded.HourglassTop,
                    accent = MaterialTheme.colorScheme.primary,
                    isArabic = isArabic,
                    testTag = "triage_opt_timer",
                    onClick = { selectedStatus = SituationStatus.REVIEW_WITH_TIMER }
                )
                SituationOptionCard(
                    status = SituationStatus.REVIEW_CLOSED,
                    selected = selectedStatus == SituationStatus.REVIEW_CLOSED,
                    icon = Icons.Rounded.Block,
                    accent = infinity.dangerRose,
                    isArabic = isArabic,
                    testTag = "triage_opt_closed",
                    onClick = { selectedStatus = SituationStatus.REVIEW_CLOSED }
                )
                SituationOptionCard(
                    status = SituationStatus.HACKED,
                    selected = selectedStatus == SituationStatus.HACKED,
                    icon = Icons.Rounded.ReportProblem,
                    accent = infinity.warnAmber,
                    isArabic = isArabic,
                    testTag = "triage_opt_hacked",
                    onClick = { selectedStatus = SituationStatus.HACKED }
                )
                SituationOptionCard(
                    status = SituationStatus.UNKNOWN,
                    selected = selectedStatus == SituationStatus.UNKNOWN,
                    icon = Icons.Rounded.HelpOutline,
                    accent = MaterialTheme.colorScheme.secondary,
                    isArabic = isArabic,
                    testTag = "triage_opt_unknown",
                    onClick = { selectedStatus = SituationStatus.UNKNOWN }
                )
            }
        }

        // Platform Selector
        item {
            GlassCard {
                Text(
                    text = if (isArabic) "اختر المنصة" else "Select Platform",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PlatformCatalog.all, key = { it.id }) { platform ->
                        FilterChip(
                            selected = selectedPlatformId == platform.id,
                            onClick = { selectedPlatformId = platform.id },
                            label = { Text(platform.shortName(isArabic), style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = { PlatformBadge(platform = platform, size = 20.dp) }
                        )
                    }
                }
            }
        }

        // Conditional Panel per Selected Status
        if (selectedStatus == SituationStatus.REVIEW_WITH_TIMER) {
            item {
                GlassCard(accentBorder = true) {
                    Text(
                        text = if (isArabic) "عدّاد المهلة الرسمية للمراجعة" else "Official Review Deadline Timer",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isArabic) {
                            "أدخل عدد الأيام المتبقية الظاهرة لك في رسالة المنصة ليحفظها التطبيق محلياً."
                        } else {
                            "Enter the remaining days shown by the platform so the app tracks it locally."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))

                    // Live persisted countdown readout
                    if (deadlineMillis > 0L) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (countdown.isExpired) infinity.dangerContainer else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Rounded.HourglassTop,
                                        contentDescription = null,
                                        tint = if (countdown.isExpired) infinity.dangerRose else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = SituationTriageEngine.formatCountdownLabel(countdown, isArabic),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (countdown.isExpired) infinity.dangerRose else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                TextButton(onClick = {
                                    deadlineMillis = 0L
                                    onClearTriage()
                                }) {
                                    Text(if (isArabic) "مسح" else "Clear")
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    // Quick Day Presets
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(1, 7, 14, 30, 180)) { days ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    val newDeadline = System.currentTimeMillis() + (days * 86_400_000L)
                                    deadlineMillis = newDeadline
                                    nowMillis = System.currentTimeMillis()
                                    onSaveTriage(selectedStatus.id, selectedPlatformId, newDeadline)
                                },
                                label = {
                                    Text(if (isArabic) "$days يوم" else "${days}d")
                                },
                                modifier = Modifier.testTag("triage_preset_${days}d")
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customDaysInput,
                            onValueChange = { txt -> customDaysInput = txt.filter { it.isDigit() }.take(3) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("triage_custom_days_input"),
                            label = { Text(if (isArabic) "عدد أيام مخصص (1–365)" else "Custom days (1–365)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp)
                        )
                        val parsedDays = customDaysInput.toIntOrNull()?.takeIf { it in 1..365 }
                        GradientGlowButton(
                            text = if (isArabic) "حفظ" else "Save",
                            enabled = parsedDays != null,
                            testTag = "triage_save_days_button",
                            onClick = {
                                parsedDays?.let { d ->
                                    val newDeadline = System.currentTimeMillis() + (d * 86_400_000L)
                                    deadlineMillis = newDeadline
                                    nowMillis = System.currentTimeMillis()
                                    onSaveTriage(selectedStatus.id, selectedPlatformId, newDeadline)
                                    customDaysInput = ""
                                }
                            }
                        )
                    }
                }
            }
        }

        if (selectedStatus == SituationStatus.REVIEW_CLOSED) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = infinity.dangerContainer,
                    border = BorderStroke(1.dp, infinity.dangerRose.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = infinity.dangerRose,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "تنبيه صريح ومهم" else "Honest Notice",
                                style = MaterialTheme.typography.titleSmall,
                                color = infinity.dangerRose,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isArabic) {
                                    "إذا أُغلقت المراجعة نهائياً من المنصة، فهذا يعني أن الطريق الرسمي قد انسدّ حالياً. لا ندّعي أبداً إمكانية فتح الحساب أو ضمان الاسترجاع، واحذر من أي شخص يطلب مالاً أو رموز تحقق مقابل ذلك."
                                } else {
                                    "If the platform permanently closed review, the official path may be exhausted. We never promise guaranteed recovery — beware anyone demanding money or verification codes."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (selectedStatus == SituationStatus.UNKNOWN) {
            item {
                val suggested = SituationTriageEngine.diagnose(qContactChanged, qSeesTimerOrError, qHasEmailAccess)
                GlassCard(accentBorder = true) {
                    Text(
                        text = if (isArabic) "تشخيص سريع من 3 أسئلة" else "Quick 3-Question Check",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    DiagnosticYesNoRow(
                        question = if (isArabic) "هل وصلك إشعار بتغيير البريد أو الرقم بدون إذنك؟" else "Did email or phone change without permission?",
                        value = qContactChanged,
                        isArabic = isArabic,
                        onSelect = { qContactChanged = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    DiagnosticYesNoRow(
                        question = if (isArabic) "هل تظهر لك رسالة خطأ أو عدّاد للمراجعة؟" else "Do you see an error notice or review timer?",
                        value = qSeesTimerOrError,
                        isArabic = isArabic,
                        onSelect = { qSeesTimerOrError = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    DiagnosticYesNoRow(
                        question = if (isArabic) "هل ما زلت تستطيع الدخول لبريدك المسجّل؟" else "Can you still access your registered email?",
                        value = qHasEmailAccess,
                        isArabic = isArabic,
                        onSelect = { qHasEmailAccess = it }
                    )
                    if (suggested != SituationStatus.UNKNOWN) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (isArabic) {
                                        "الوضع الأقرب لحالتك: ${suggested.title(true)}"
                                    } else {
                                        "Closest match: ${suggested.title(false)}"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(8.dp))
                                GradientGlowButton(
                                    text = if (isArabic) "اعتماد هذه الحالة والمتابعة" else "Apply This Status",
                                    testTag = "triage_apply_diagnosis_button",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        selectedStatus = suggested
                                        onSaveTriage(suggested.id, selectedPlatformId, if (suggested == SituationStatus.REVIEW_WITH_TIMER) deadlineMillis else 0L)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Honest Guidance Steps
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isArabic) "الخطوات الرسمية الصادقة" else "Honest Official Steps",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    StatusPill(
                        text = selectedStatus.shortLabel(isArabic),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(10.dp))
                guidance.forEach { step ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Working Action Buttons (no dead buttons!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GradientGlowButton(
                    text = if (isArabic) "إنشاء قضية استرداد وتوثيق الوضع" else "Create Recovery Case for Status",
                    testTag = "triage_create_case_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onSaveTriage(
                            selectedStatus.id,
                            selectedPlatformId,
                            if (selectedStatus == SituationStatus.REVIEW_WITH_TIMER) deadlineMillis else 0L
                        )
                        onStartCase(selectedPlatformId, selectedStatus.toSuggestedIssue())
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            runCatching { uriHandler.openUri(activePlatform.primaryRecoveryUrl) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("triage_open_official_url"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isArabic) "الرابط الرسمي" else "Official Portal", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onDraftAppeal(selectedPlatformId, selectedStatus.toSuggestedIssue()) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("triage_draft_appeal_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isArabic) "صياغة اعتراض" else "Draft Appeal", maxLines = 1)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = if (selectedStatus == SituationStatus.REVIEW_CLOSED || selectedStatus == SituationStatus.HACKED) {
                            onOpenScamDetector
                        } else {
                            onOpenVisionLab
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("triage_secondary_tool_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedStatus == SituationStatus.REVIEW_CLOSED || selectedStatus == SituationStatus.HACKED) {
                                Icons.Rounded.Security
                            } else {
                                Icons.Rounded.DocumentScanner
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (selectedStatus == SituationStatus.REVIEW_CLOSED || selectedStatus == SituationStatus.HACKED) {
                                if (isArabic) "كاشف النصابين" else "Scam Detector"
                            } else {
                                if (isArabic) "فحص لقطة شاشة" else "Scan Screenshot"
                            },
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenChat,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("triage_open_chat_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isArabic) "اسأل المساعد" else "Ask Assistant", maxLines = 1)
                    }
                }
            }
        }

        item {
            OfficialBoundaryBanner()
        }
    }
}

@Composable
private fun SituationOptionCard(
    status: SituationStatus,
    selected: Boolean,
    icon: ImageVector,
    accent: Color,
    isArabic: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = status.title(isArabic),
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = status.title(isArabic),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = status.desc(isArabic),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun DiagnosticYesNoRow(
    question: String,
    value: Boolean?,
    isArabic: Boolean,
    onSelect: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = question,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = value == true,
                onClick = { onSelect(true) },
                label = { Text(if (isArabic) "نعم" else "Yes") }
            )
            FilterChip(
                selected = value == false,
                onClick = { onSelect(false) },
                label = { Text(if (isArabic) "لا" else "No") }
            )
        }
    }
}
