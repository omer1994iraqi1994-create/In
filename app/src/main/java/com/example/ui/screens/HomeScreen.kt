package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.local.RecoveryCaseEntity
import com.example.data.model.CaseStatus
import com.example.data.model.IssueType
import com.example.data.model.PlatformCatalog
import com.example.data.model.SituationStatus
import com.example.data.model.SituationTriageEngine
import com.example.data.util.QuantumFileEngine
import com.example.data.util.SystemHealthSnapshot
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.CompletenessRing
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientGlowButton
import com.example.ui.components.LocalAppStrings
import com.example.ui.components.OfficialBoundaryBanner
import com.example.ui.components.PlatformBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TitanCoreOrb
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalInfinityColors

@Composable
fun HomeScreen(
    cases: List<RecoveryCaseEntity>,
    appealsCount: Int,
    scansCount: Int,
    visionCount: Int,
    vaultFilesCount: Int,
    duplicateGroupsCount: Int,
    openAlertsCount: Int,
    systemHealth: SystemHealthSnapshot,
    isDarkTheme: Boolean,
    savedTriageStatus: String = "",
    savedTriageDeadlineMillis: Long = 0L,
    onOpenTriage: () -> Unit = {},
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onRefreshHealth: () -> Unit,
    onOpenCreateCase: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenToolTab: (Int) -> Unit,
    onOpenChat: () -> Unit,
    onOpenPlatforms: () -> Unit,
    onOpenCases: () -> Unit,
    onSelectPlatform: (String) -> Unit,
    onSelectCase: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val infinity = LocalInfinityColors.current
    val isArabic = strings.isArabic

    val avgReadiness = if (cases.isEmpty()) 0 else cases.map { it.completenessScore }.average().toInt()
    val activeCasesCount = cases.count { it.status != "resolved" && it.status != "closed" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header with animated TITAN Core Orb + Theme/Language Switches
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TitanCoreOrb(size = 42.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.appTitle,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = strings.appSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier.testTag("toggle_language_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = if (isArabic) "Switch to English" else "التبديل إلى العربية",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("toggle_theme_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isArabic) "تبديل المظهر" else "Toggle theme",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Sample AI Notice Banner
        item {
            AiSampleNoticeBanner()
        }

        // Featured Feature #1: "شنو وضعك؟" (What's Your Situation?) Triage Card
        item {
            val activeTriage = SituationStatus.fromId(savedTriageStatus)
            val countdown = if (activeTriage == SituationStatus.REVIEW_WITH_TIMER && savedTriageDeadlineMillis > 0L) {
                SituationTriageEngine.computeCountdown(savedTriageDeadlineMillis)
            } else null

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_situation_triage_card"),
                accentBorder = true,
                onClick = onOpenTriage
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (countdown != null) Icons.Rounded.HourglassTop else Icons.Rounded.HelpOutline,
                            contentDescription = if (isArabic) "شنو وضعك؟" else "What's your situation?",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "شنو وضعك؟" else "What's Your Situation?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                countdown != null -> SituationTriageEngine.formatCountdownLabel(countdown, isArabic)
                                activeTriage != null -> activeTriage.title(isArabic)
                                isArabic -> "مراجعة بعدّاد • مراجعة مغلقة • اختراق • غير معروف"
                                else -> "Open review • Closed • Hacked • Not sure"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (countdown != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(
                        text = if (activeTriage != null) activeTriage.shortLabel(isArabic) else if (isArabic) "ابدأ" else "Start",
                        tint = if (activeTriage == SituationStatus.REVIEW_CLOSED) infinity.dangerRose else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Hero Banner Card with generated 3D Prism artwork
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_infinity_hero_1798561608778)
            } else null

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                AsyncImage(
                    model = R.drawable.img_infinity_hero_1798561608778,
                    contentDescription = "Recovery AI X Infinity Banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE8070818),
                                    Color(0xB80A0C22),
                                    Color(0x660A0C22)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill(
                        text = if (isArabic) "TITAN X ∞ • Android ${systemHealth.androidVersion}" else "TITAN X ∞ • Android ${systemHealth.androidVersion}",
                        tint = Color(0xFF7DD3FC)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = strings.heroTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.heroBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5DDF8),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(16.dp))
                    GradientGlowButton(
                        text = strings.heroCta,
                        onClick = onOpenCreateCase,
                        testTag = "hero_create_case_button",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
        }

        // Core Telemetry & Readiness Ring Card
        item {
            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CompletenessRing(
                        percentage = if (cases.isEmpty()) 0 else avgReadiness,
                        size = 82.dp,
                        strokeWidth = 8.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.coreReadiness,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (cases.isEmpty()) {
                                if (isArabic) "افتح قضية ليحسب المحرك اكتمال بياناتك والخطوات الناقصة." else "Open a case so Infinity Core scores your readiness."
                            } else {
                                if (isArabic) "متوسط اكتمال الملفات لـ $activeCasesCount قضية نشطة." else "Average completeness across $activeCasesCount active cases."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatPill(
                                label = if (isArabic) "قضايا" else "Cases",
                                value = "${cases.size}",
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatPill(
                                label = if (isArabic) "اعتراضات" else "Appeals",
                                value = "$appealsCount",
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatPill(
                                label = if (isArabic) "فحوصات" else "Scans",
                                value = "${scansCount + visionCount}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Real-Time Device & Vault Telemetry Card (strictly real StatFs + DB data)
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "مراقبة النظام الفعلية" else "Live Device Telemetry",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onRefreshHealth,
                        modifier = Modifier.testTag("home_refresh_health_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = if (isArabic) "تحديث القياسات" else "Refresh telemetry",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (systemHealth.usedPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isArabic) {
                            "المستخدم: ${QuantumFileEngine.formatBytes(systemHealth.usedStorageBytes)} (${systemHealth.usedPercent}%)"
                        } else {
                            "Used: ${QuantumFileEngine.formatBytes(systemHealth.usedStorageBytes)} (${systemHealth.usedPercent}%)"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isArabic) {
                            "المتاح: ${QuantumFileEngine.formatBytes(systemHealth.freeStorageBytes)}"
                        } else {
                            "Free: ${QuantumFileEngine.formatBytes(systemHealth.freeStorageBytes)}"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatPill(
                        label = if (isArabic) "ملفات الخزنة" else "Vault",
                        value = "$vaultFilesCount",
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatPill(
                        label = if (isArabic) "مكررات" else "Dupes",
                        value = "$duplicateGroupsCount",
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatPill(
                        label = if (isArabic) "تنبيهات أمنية" else "Alerts",
                        value = "$openAlertsCount",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = "${systemHealth.transportLabel} • SDK ${systemHealth.sdkInt}",
                        tint = if (systemHealth.isOnline) infinity.safeGreen else infinity.warnAmber
                    )
                    StatusPill(
                        text = if (systemHealth.usesBroadStoragePermission) {
                            if (isArabic) "صلاحية تخزين واسعة" else "Broad storage"
                        } else {
                            if (isArabic) "SAF آمن فقط" else "Zero broad perms"
                        },
                        tint = if (systemHealth.usesBroadStoragePermission) infinity.dangerRose else MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Quick Core Modules
        item {
            SectionHeader(title = strings.quickModules)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickModuleCard(
                        title = strings.toolVision,
                        subtitle = if (isArabic) "ML Kit OCR ومقارنة" else "ML Kit OCR & Compare",
                        icon = Icons.Rounded.DocumentScanner,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = { onOpenToolTab(0) },
                        testTag = "quick_vision_card",
                        modifier = Modifier.weight(1f)
                    )
                    QuickModuleCard(
                        title = strings.toolAppeal,
                        subtitle = strings.toolAppealDesc,
                        icon = Icons.Rounded.Description,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenToolTab(1) },
                        testTag = "quick_appeal_card",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickModuleCard(
                        title = strings.toolShield,
                        subtitle = if (isArabic) "تصيد، رسائل، ملفات" else "URLs, Scams & Files",
                        icon = Icons.Rounded.Security,
                        accent = infinity.safeGreen,
                        onClick = { onOpenToolTab(2) },
                        testTag = "quick_shield_card",
                        modifier = Modifier.weight(1f)
                    )
                    QuickModuleCard(
                        title = strings.navVault,
                        subtitle = if (isArabic) "استرداد، نسخ، أتمتة" else "SAF, Backup & Rules",
                        icon = Icons.Rounded.Inventory2,
                        accent = infinity.warnAmber,
                        onClick = onOpenVault,
                        testTag = "quick_vault_card",
                        modifier = Modifier.weight(1f)
                    )
                }
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_chat_card"),
                    onClick = onOpenChat,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = strings.toolChat,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.toolChat,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) "لهجة عراقية • قراءة OCR للصور • ذاكرة يتحكم بها المستخدم" else "Iraqi Dialect • OCR Attachments • User Memories",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Horizontal Platforms Strip (links to the 7 official portals screen)
        item {
            SectionHeader(
                title = strings.globalPlatformsTitle,
                actionLabel = strings.viewAll,
                onAction = onOpenPlatforms
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(PlatformCatalog.all, key = { it.id }) { platform ->
                    GlassCard(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        onClick = { onSelectPlatform(platform.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlatformBadge(platform = platform, size = 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = platform.shortName(isArabic),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Recent Cases
        item {
            SectionHeader(
                title = strings.recentCases,
                actionLabel = if (cases.isNotEmpty()) strings.viewAll else null,
                onAction = onOpenCases
            )
        }
        if (cases.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.noCasesYet,
                    subtitle = if (isArabic) {
                        "أضف حسابك المتضرر لتحليل المعلومات الناقصة، بناء خطة استرداد رسمية، وتصدير ملف PDF."
                    } else {
                        "Add an affected account to track missing info, official actions, and export PDF dossiers."
                    },
                    ctaLabel = strings.createFirstCase,
                    onCta = onOpenCreateCase
                )
            }
        } else {
            items(cases.take(3), key = { it.id }) { item ->
                AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically { it / 4 }) {
                    CompactCaseRow(caseEntity = item, onClick = { onSelectCase(item.id) })
                }
            }
        }

        // Official transparency note
        item {
            OfficialBoundaryBanner()
        }
    }
}

@Composable
private fun MiniStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.testTag(testTag),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CompactCaseRow(
    caseEntity: RecoveryCaseEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = LocalAppStrings.current.isArabic
    val platform = PlatformCatalog.byId(caseEntity.platformId)
    val issue = IssueType.fromId(caseEntity.issueType)
    val status = CaseStatus.fromId(caseEntity.status)
    val infinity = LocalInfinityColors.current

    val statusColor = when (status) {
        CaseStatus.RESOLVED -> infinity.safeGreen
        CaseStatus.SUBMITTED, CaseStatus.WAITING_REPLY -> MaterialTheme.colorScheme.secondary
        CaseStatus.APPEAL_READY -> MaterialTheme.colorScheme.primary
        CaseStatus.CLOSED -> infinity.mutedText
        CaseStatus.DIAGNOSING -> infinity.warnAmber
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlatformBadge(platform = platform, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = caseEntity.accountHandle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${platform.shortName(isArabic)} • ${issue.label(isArabic)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = status.label(isArabic), tint = statusColor)
                    Text(
                        text = caseEntity.caseCode,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = infinity.mutedText
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            CompletenessRing(percentage = caseEntity.completenessScore, size = 48.dp, strokeWidth = 5.dp)
        }
    }
}
