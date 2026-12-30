package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.local.AppealEntity
import com.example.data.model.AppealTone
import com.example.data.model.GeneratedAppeal
import com.example.data.model.IssueType
import com.example.data.model.PlatformCatalog
import com.example.data.model.ReplyAnalysis
import com.example.data.util.DateTimeUtils
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientGlowButton
import com.example.ui.components.LocalAppStrings
import com.example.ui.components.PlatformBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalInfinityColors

private data class AppealLangOption(val code: String, val label: String)

private val appealLanguages = listOf(
    AppealLangOption("ar", "العربية"),
    AppealLangOption("en", "English"),
    AppealLangOption("fr", "Français"),
    AppealLangOption("tr", "Türkçe"),
    AppealLangOption("es", "Español")
)

@Composable
fun AppealFactoryContent(
    isGenerating: Boolean,
    generatedAppeal: GeneratedAppeal?,
    isAnalyzingReply: Boolean,
    replyAnalysis: ReplyAnalysis?,
    socialExportReport: com.example.data.util.SocialExportReport?,
    history: List<AppealEntity>,
    prefillPlatformId: String?,
    prefillIssueType: IssueType?,
    onConsumePrefill: () -> Unit,
    onGenerateAppeal: (
        platformId: String,
        handle: String,
        issueType: IssueType,
        languageCode: String,
        tone: AppealTone,
        details: String,
        truthConfirmed: Boolean
    ) -> Unit,
    onAnalyzeReply: (platformId: String, replyText: String) -> Unit,
    onAnalyzeSocialExport: (android.content.Context, android.net.Uri) -> Unit,
    onDeleteAppeal: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isArabic = strings.isArabic
    val infinity = LocalInfinityColors.current
    val context = LocalContext.current

    val socialExportPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onAnalyzeSocialExport(context, uri) }

    var platformId by remember { mutableStateOf("instagram") }
    var issueType by remember { mutableStateOf(IssueType.DISABLED) }
    var handle by remember { mutableStateOf("") }
    var appealLang by remember { mutableStateOf(if (isArabic) "ar" else "en") }
    var tone by remember { mutableStateOf(AppealTone.FORMAL) }
    var factualDetails by remember { mutableStateOf("") }
    var truthConfirmed by remember { mutableStateOf(true) }
    var replyText by remember { mutableStateOf("") }

    LaunchedEffect(prefillPlatformId, prefillIssueType) {
        if (prefillPlatformId != null) platformId = prefillPlatformId
        if (prefillIssueType != null) issueType = prefillIssueType
        if (prefillPlatformId != null || prefillIssueType != null) onConsumePrefill()
    }

    fun copyText(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("appeal", text))
        onShowMessage(if (isArabic) "تم نسخ الرسالة" else "Copied to clipboard")
    }

    fun shareText(subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, "$subject\n\n$body")
        }
        context.startActivity(Intent.createChooser(intent, if (isArabic) "مشاركة الاعتراض" else "Share Appeal"))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { AiSampleNoticeBanner() }

        // Composer Card
        item {
            GlassCard(accentBorder = true) {
                Text(
                    text = if (isArabic) "مصنع الاعتراضات الرسمي" else "Smart Appeal Factory",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))

                Text(
                    text = if (isArabic) "المنصة" else "Platform",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PlatformCatalog.all, key = { it.id }) { p ->
                        FilterChip(
                            selected = platformId == p.id,
                            onClick = { platformId = p.id },
                            label = { Text(p.shortName(isArabic), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (isArabic) "نوع المشكلة" else "Issue Type",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IssueType.entries) { it ->
                        FilterChip(
                            selected = issueType == it,
                            onClick = { issueType = it },
                            label = { Text(it.label(isArabic), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (isArabic) "لغة الاعتراض" else "Appeal Language",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(appealLanguages) { lang ->
                        FilterChip(
                            selected = appealLang == lang.code,
                            onClick = { appealLang = lang.code },
                            label = { Text(lang.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (isArabic) "أسلوب الصياغة" else "Tone",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppealTone.entries) { t ->
                        FilterChip(
                            selected = tone == t,
                            onClick = { tone = t },
                            label = { Text(t.label(isArabic), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("appeal_handle_input"),
                    label = { Text(if (isArabic) "اسم المستخدم أو البريد / الرقم" else "Username, Email, or Phone") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = factualDetails,
                    onValueChange = { factualDetails = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("appeal_details_input"),
                    label = {
                        Text(
                            if (isArabic) "الوقائع الحقيقية فقط (لا تُدخِل كلمة مرور أو OTP)" else "Real facts only (no passwords or OTP codes)"
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = truthConfirmed,
                        onCheckedChange = { truthConfirmed = it },
                        modifier = Modifier.testTag("appeal_truth_checkbox")
                    )
                    Text(
                        text = if (isArabic) {
                            "أؤكد أن جميع البيانات حقيقية وخالية من أي معلومات مختلقة."
                        } else {
                            "I confirm all details are factual with no fabricated claims."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(8.dp))
                GradientGlowButton(
                    text = if (isArabic) "توليد وحفظ الاعتراض" else "Generate & Save Appeal",
                    onClick = {
                        onGenerateAppeal(
                            platformId,
                            handle,
                            issueType,
                            appealLang,
                            tone,
                            factualDetails,
                            truthConfirmed
                        )
                    },
                    enabled = !isGenerating && truthConfirmed,
                    testTag = "appeal_generate_button",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                if (isGenerating) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Generated Result Card
        if (generatedAppeal != null) {
            item {
                GlassCard(accentBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "المسودة الرسمية الجاهزة" else "Generated Draft",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill(text = if (isArabic) "تجريبي" else "Sample", tint = infinity.warnAmber)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = generatedAppeal.subject,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = generatedAppeal.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    generatedAppeal.improvementNotes.forEach { note ->
                        Text(
                            text = "• $note",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { copyText("${generatedAppeal.subject}\n\n${generatedAppeal.body}") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("appeal_copy_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "نسخ" else "Copy")
                        }
                        OutlinedButton(
                            onClick = { shareText(generatedAppeal.subject, generatedAppeal.body) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("appeal_share_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "مشاركة" else "Share")
                        }
                    }
                }
            }
        }

        // Support Reply Analyzer
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.MarkEmailRead,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "محلل ردود الدعم" else "Support Reply Analyzer",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reply_analyzer_input"),
                    label = {
                        Text(if (isArabic) "ألصق نص رد الدعم أو رسالة الرفض هنا" else "Paste support or rejection email here")
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(10.dp))
                GradientGlowButton(
                    text = if (isArabic) "تحليل الرد" else "Analyze Reply",
                    onClick = { onAnalyzeReply(platformId, replyText) },
                    enabled = replyText.isNotBlank() && !isAnalyzingReply,
                    testTag = "reply_analyze_button",
                    modifier = Modifier.fillMaxWidth()
                )
                if (isAnalyzingReply) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (replyAnalysis != null) {
                    Spacer(Modifier.height(12.dp))
                    StatusPill(text = replyAnalysis.outcomeLabel, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = replyAnalysis.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = (if (isArabic) "الخطوة التالية: " else "Next action: ") + replyAnalysis.nextAction,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Authorized Social Export Data Analyzer (.txt / .json)
        item {
            GlassCard(accentBorder = true) {
                Text(
                    text = if (isArabic) "محلل البيانات المصدّرة (WhatsApp / Telegram / Meta)" else "Authorized Social Export Analyzer",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isArabic) {
                        "اختر ملف محادثة أو أرشيف مصدّر بصلاحيتك (.txt أو .json) لتحليله محلياً وكشف الروابط المشبوهة."
                    } else {
                        "Pick an authorized exported chat or archive (.txt/.json) to summarize locally and flag phishing links."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { socialExportPicker.launch(arrayOf("text/*", "application/json", "*/*")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("social_export_pick_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isArabic) "اختيار ملف مصدّر (.txt / .json)" else "Pick Exported File (.txt / .json)")
                }
                if (socialExportReport != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isArabic) socialExportReport.summaryAr else socialExportReport.summaryEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (socialExportReport.topSenders.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = (if (isArabic) "أكثر المشاركين: " else "Top senders: ") +
                                socialExportReport.topSenders.joinToString(", ") { "${it.first} (${it.second})" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (socialExportReport.suspiciousLinks.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        StatusPill(
                            text = if (isArabic) "${socialExportReport.suspiciousLinks.size} رابط مشبوه" else "${socialExportReport.suspiciousLinks.size} suspicious link(s)",
                            tint = infinity.dangerRose
                        )
                    }
                }
            }
        }

        // History
        if (history.isNotEmpty()) {
            item {
                Text(
                    text = if (isArabic) "سجل الاعتراضات المحفوظة (${history.size})" else "Saved Appeal History (${history.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            items(history, key = { it.id }) { item ->
                val p = PlatformCatalog.byId(item.platformId)
                GlassCard(contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlatformBadge(platform = p, size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.subject,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "${item.languageCode.uppercase()} • ${DateTimeUtils.formatDate(item.createdAtMillis, isArabic)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = infinity.mutedText
                            )
                        }
                        IconButton(onClick = { copyText("${item.subject}\n\n${item.body}") }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDeleteAppeal(item.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = infinity.mutedText)
                        }
                    }
                }
            }
        }
    }
}
