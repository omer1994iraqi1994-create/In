package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CyberScanEntity
import com.example.data.model.CyberScanResult
import com.example.data.util.DateTimeUtils
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientGlowButton
import com.example.ui.components.LocalAppStrings
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalInfinityColors

@Composable
fun CyberShieldContent(
    latestResult: CyberScanResult?,
    history: List<CyberScanEntity>,
    onScanUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = LocalAppStrings.current.isArabic
    val infinity = LocalInfinityColors.current
    var urlInput by remember { mutableStateOf("") }

    val quickSamples = listOf(
        "https://help.instagram.com/",
        "http://insta-unlock-appeal.xyz/verify-login",
        "https://bit.ly/fake-recovery-demo"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Crystal Cyber Shield Hero
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_cyber_shield_1798561608765)
            } else null

            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_cyber_shield_1798561608765,
                        contentDescription = "Cyber Protection Shield",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "فاحص الروابط ومكافحة التصيد" else "Official Link & Phishing Shield",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isArabic) {
                                "فحص محلي 100% دون فتح الرابط أو الاتصال به. يكشف المواقع المزيفة وانتحال النطاقات."
                            } else {
                                "100% local static URL inspection — never opens untrusted links."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // URL Input & Quick Test Chips
        item {
            GlassCard {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cyber_url_input"),
                    label = {
                        Text(if (isArabic) "ألصق الرابط المشبوه أو الرسمي هنا" else "Paste official or suspicious URL")
                    },
                    placeholder = { Text("https://help.instagram.com/", fontFamily = JetBrainsMonoFontFamily) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isArabic) "روابط اختبار سريعة:" else "Quick test examples:",
                    style = MaterialTheme.typography.labelSmall,
                    color = infinity.mutedText
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickSamples) { sample ->
                        AssistChip(
                            onClick = {
                                urlInput = sample
                                onScanUrl(sample)
                            },
                            label = {
                                Text(
                                    text = sample.removePrefix("https://").removePrefix("http://").take(22),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.5.sp
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                GradientGlowButton(
                    text = if (isArabic) "فحص أمان الرابط" else "Verify URL Safety",
                    onClick = { onScanUrl(urlInput) },
                    enabled = urlInput.isNotBlank(),
                    testTag = "cyber_scan_button",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Security,
                            contentDescription = null,
                            tint = Color(0xFF070918),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }

        // Live Scan Verdict
        if (latestResult != null) {
            item {
                val (verdictColor, verdictLabel, verdictIcon) = when (latestResult.verdict) {
                    "OFFICIAL" -> Triple(
                        infinity.safeGreen,
                        if (isArabic) "نطاق رسمي موثوق" else "Verified Official",
                        Icons.Rounded.CheckCircle
                    )
                    "DANGEROUS" -> Triple(
                        infinity.dangerRose,
                        if (isArabic) "خطر تصيد مرتفع" else "High Phishing Risk",
                        Icons.Rounded.Dangerous
                    )
                    else -> Triple(
                        infinity.warnAmber,
                        if (isArabic) "مشبوه / غير رسمي" else "Suspicious / Unverified",
                        Icons.Rounded.WarningAmber
                    )
                }

                GlassCard(accentBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(verdictIcon, contentDescription = null, tint = verdictColor, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = verdictLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = verdictColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = latestResult.normalizedHost.ifEmpty { latestResult.inputUrl },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        StatusPill(
                            text = "${latestResult.riskScore}/100",
                            tint = verdictColor
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { latestResult.riskScore / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = verdictColor,
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    latestResult.findings.forEach { finding ->
                        val fColor = when (finding.severity) {
                            "SAFE" -> infinity.safeGreen
                            "HIGH" -> infinity.dangerRose
                            else -> infinity.warnAmber
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = fColor.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, fColor.copy(alpha = 0.28f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isArabic) finding.titleAr else finding.titleEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = fColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isArabic) finding.detailAr else finding.detailEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isArabic) latestResult.adviceAr else latestResult.adviceEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Anti-Scam Privacy Pledge Card
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(infinity.safeGreen.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = infinity.safeGreen, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isArabic) "ميثاق الأمان وحماية البيانات" else "Zero-Trust Privacy Pledge",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                val rules = if (isArabic) listOf(
                    "لا نطلب ولا نخزّن كلمات المرور إطلاقاً.",
                    "لا نطلب ولا نخزّن رموز التحقق (OTP / 2FA).",
                    "لا نقدّم أي أدوات لتجاوز الحماية أو المصادقة.",
                    "احذر أي شخص يطلب مالاً أو يزعم امتلاك «واسطات» داخل Meta أو TikTok."
                ) else listOf(
                    "We never ask for or store passwords.",
                    "We never ask for or store OTP / 2FA verification codes.",
                    "We never provide security bypass tools.",
                    "Beware anyone demanding payment or claiming insider access at Meta, TikTok, or Google."
                )
                rules.forEach { rule ->
                    Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = infinity.safeGreen,
                            modifier = Modifier
                                .size(15.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(rule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Scan history
        if (history.isNotEmpty()) {
            item {
                Text(
                    text = if (isArabic) "سجل الفحوصات السابقة" else "Recent URL Scans",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            items(history.take(8), key = { it.id }) { scan ->
                val color = when (scan.verdict) {
                    "OFFICIAL" -> infinity.safeGreen
                    "DANGEROUS" -> infinity.dangerRose
                    else -> infinity.warnAmber
                }
                GlassCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = scan.host.ifEmpty { scan.inputUrl },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = DateTimeUtils.formatDateTime(scan.timestampMillis, isArabic),
                                style = MaterialTheme.typography.labelSmall,
                                color = infinity.mutedText
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusPill(text = "${scan.riskScore}%", tint = color)
                    }
                }
            }
        }
    }
}
