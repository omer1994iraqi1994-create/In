package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AutomationRuleEntity
import com.example.data.local.UserMemoryEntity
import com.example.data.local.UserPreferences
import com.example.data.local.VaultFileEntity
import com.example.data.util.DateTimeUtils
import com.example.data.util.DuplicateGroup
import com.example.data.util.QuantumFileEngine
import com.example.data.util.SystemHealthSnapshot
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientGlowButton
import com.example.ui.components.LocalAppStrings
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalInfinityColors

@Composable
fun QuantumVaultScreen(
    vaultFiles: List<VaultFileEntity>,
    duplicateGroups: List<DuplicateGroup>,
    isScanning: Boolean,
    automationRules: List<AutomationRuleEntity>,
    userMemories: List<UserMemoryEntity>,
    systemHealth: SystemHealthSnapshot,
    preferences: UserPreferences,
    providerStatusText: String?,
    onScanFolder: (Uri) -> Unit,
    onReVerifyFile: (VaultFileEntity) -> Unit,
    onDeleteIndexedFile: (Long) -> Unit,
    onExportBackupJson: (android.content.Context, Uri) -> Unit,
    onRestoreBackupJson: (android.content.Context, Uri) -> Unit,
    onExportVaultCsv: (android.content.Context) -> Unit,
    onExportFullTxt: (android.content.Context) -> Unit,
    onToggleRule: (AutomationRuleEntity, Boolean) -> Unit,
    onRunRuleNow: (String) -> Unit,
    onAddMemory: (String, String) -> Unit,
    onToggleMemory: (Long, Boolean) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onSaveProviderConfig: (String, String) -> Unit,
    onTestProvider: (String) -> Unit,
    onRefreshHealth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = LocalAppStrings.current.isArabic
    var subTab by remember { mutableIntStateOf(0) }
    val tabs = if (isArabic) listOf("الخزنة والاسترداد", "الأتمتة والنظام") else listOf("Vault & Recovery", "Automation & System")

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = if (isArabic) "مركز الاسترداد والملفات" else "Quantum Recovery & Vault",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            SecondaryTabRow(
                selectedTabIndex = subTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                tabs.forEachIndexed { i, title ->
                    Tab(
                        selected = subTab == i,
                        onClick = { subTab = i },
                        modifier = Modifier.testTag("vault_tab_$i"),
                        text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                    )
                }
            }
        }

        if (subTab == 0) {
            VaultFilesTabContent(
                vaultFiles = vaultFiles,
                duplicateGroups = duplicateGroups,
                isScanning = isScanning,
                systemHealth = systemHealth,
                onScanFolder = onScanFolder,
                onReVerifyFile = onReVerifyFile,
                onDeleteIndexedFile = onDeleteIndexedFile,
                onExportBackupJson = onExportBackupJson,
                onRestoreBackupJson = onRestoreBackupJson,
                onExportVaultCsv = onExportVaultCsv,
                onExportFullTxt = onExportFullTxt
            )
        } else {
            AutomationSystemTabContent(
                rules = automationRules,
                memories = userMemories,
                systemHealth = systemHealth,
                preferences = preferences,
                providerStatusText = providerStatusText,
                onToggleRule = onToggleRule,
                onRunRuleNow = onRunRuleNow,
                onAddMemory = onAddMemory,
                onToggleMemory = onToggleMemory,
                onDeleteMemory = onDeleteMemory,
                onSaveProviderConfig = onSaveProviderConfig,
                onTestProvider = onTestProvider,
                onRefreshHealth = onRefreshHealth
            )
        }
    }
}

@Composable
private fun VaultFilesTabContent(
    vaultFiles: List<VaultFileEntity>,
    duplicateGroups: List<DuplicateGroup>,
    isScanning: Boolean,
    systemHealth: SystemHealthSnapshot,
    onScanFolder: (Uri) -> Unit,
    onReVerifyFile: (VaultFileEntity) -> Unit,
    onDeleteIndexedFile: (Long) -> Unit,
    onExportBackupJson: (android.content.Context, Uri) -> Unit,
    onRestoreBackupJson: (android.content.Context, Uri) -> Unit,
    onExportVaultCsv: (android.content.Context) -> Unit,
    onExportFullTxt: (android.content.Context) -> Unit
) {
    val isArabic = LocalAppStrings.current.isArabic
    val infinity = LocalInfinityColors.current
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var inspectedFile by remember { mutableStateOf<VaultFileEntity?>(null) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri -> if (uri != null) onScanFolder(uri) }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportBackupJson(context, uri) }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onRestoreBackupJson(context, uri) }

    val categories = listOf(
        "ALL" to (if (isArabic) "الكل" else "All"),
        "PHOTO" to (if (isArabic) "صور" else "Photos"),
        "VIDEO" to (if (isArabic) "فيديو" else "Video"),
        "AUDIO" to (if (isArabic) "صوت" else "Audio"),
        "DOCUMENT" to (if (isArabic) "مستندات" else "Docs"),
        "BACKUP" to (if (isArabic) "نسخ" else "Backups")
    )

    val filtered = vaultFiles.filter { f ->
        (selectedCategory == "ALL" || f.category == selectedCategory) &&
            (searchQuery.isBlank() || f.displayName.contains(searchQuery, ignoreCase = true))
    }
    val totalReclaimable = duplicateGroups.sumOf { it.reclaimableBytes }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Real Storage Bar
        item {
            GlassCard(accentBorder = true) {
                Text(
                    text = if (isArabic) "التخزين الفعلي للجهاز" else "Real Device Storage",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${QuantumFileEngine.formatBytes(systemHealth.usedStorageBytes)} / ${QuantumFileEngine.formatBytes(systemHealth.totalStorageBytes)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "${systemHealth.usedPercent}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { systemHealth.usedPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isArabic) {
                        "المساحة المتاحة: ${QuantumFileEngine.formatBytes(systemHealth.freeStorageBytes)} • ملفات مفهرسة: ${vaultFiles.size}"
                    } else {
                        "Free space: ${QuantumFileEngine.formatBytes(systemHealth.freeStorageBytes)} • Indexed files: ${vaultFiles.size}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Actions: Scan Folder via SAF + Backup/Restore JSON + Export CSV/TXT
        item {
            GlassCard {
                GradientGlowButton(
                    text = if (isArabic) "فحص مجلد مصرح به (SAF)" else "Scan Authorized Folder (SAF)",
                    onClick = { folderPicker.launch(null) },
                    enabled = !isScanning,
                    testTag = "vault_scan_folder_button",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    }
                )
                if (isScanning) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { backupExportLauncher.launch("TitanBackup_${System.currentTimeMillis()}.json") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vault_backup_export_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isArabic) "نسخ JSON" else "Backup JSON", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { backupImportLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vault_backup_restore_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isArabic) "استعادة" else "Restore", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onExportVaultCsv(context) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isArabic) "تصدير CSV" else "Export CSV", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onExportFullTxt(context) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isArabic) "تقرير TXT" else "Export TXT", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Honest Android Recovery Boundaries Notice
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (isArabic) "شفافية حدود استرداد الملفات على Android" else "Honest Android Recovery Limits",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isArabic) {
                            "يمكننا فهرسة المجلدات المصرح بها (SAF)، اكتشاف النسخ الاحتياطية والملفات المكررة، والتحقق من سلامتها بـ SHA-256. لا يدعم Android استرداد البيانات المحذوفة نهائياً من المساحة المُفرغة بدون صلاحيات root أو نسخ احتياطية سحابية مسبقة."
                        } else {
                            "We genuinely index authorized SAF folders, discover backups, detect exact SHA-256 duplicates, and verify file integrity. Permanently overwritten/trimmed flash data cannot be recovered on non-rooted Android without prior backups."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Duplicates Summary Card
        if (duplicateGroups.isNotEmpty()) {
            item {
                GlassCard(accentBorder = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FileCopy, contentDescription = null, tint = infinity.warnAmber, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) {
                                "${duplicateGroups.size} مجموعات مكررة • قابل للتوفير: ${QuantumFileEngine.formatBytes(totalReclaimable)}"
                            } else {
                                "${duplicateGroups.size} duplicate group(s) • Reclaimable: ${QuantumFileEngine.formatBytes(totalReclaimable)}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = infinity.warnAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    duplicateGroups.take(4).forEach { grp ->
                        Text(
                            text = "• ${grp.files.size}× ${grp.files.first().displayName} (${QuantumFileEngine.formatBytes(grp.reclaimableBytes)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Search & Category Filters
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vault_search_input"),
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(if (isArabic) "ابحث في الملفات المفهرسة..." else "Search indexed files...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { (key, label) ->
                    FilterChip(
                        selected = selectedCategory == key,
                        onClick = { selectedCategory = key },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = if (isArabic) "لا توجد ملفات مفهرسة حالياً" else "No indexed files yet",
                    subtitle = if (isArabic) {
                        "اضغط «فحص مجلد مصرح به» لاختيار مجلد Download أو Documents أو النسخ الاحتياطية."
                    } else {
                        "Tap 'Scan Authorized Folder' to index Downloads, Documents, or Backup folders securely via SAF."
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { file ->
                val statusTint = when (file.integrityStatus) {
                    "VERIFIED" -> infinity.safeGreen
                    "CHANGED" -> infinity.dangerRose
                    else -> infinity.warnAmber
                }
                GlassCard(
                    onClick = { inspectedFile = file },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.InsertDriveFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = file.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${file.category} • ${QuantumFileEngine.formatBytes(file.sizeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(text = file.integrityStatus, tint = statusTint)
                    }
                }
            }
        }
    }

    if (inspectedFile != null) {
        val f = inspectedFile!!
        AlertDialog(
            onDismissRequest = { inspectedFile = null },
            title = { Text(f.displayName, fontWeight = FontWeight.Bold, maxLines = 2) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${if (isArabic) "التصنيف:" else "Category:"} ${f.category}")
                    Text("${if (isArabic) "النوع:" else "MIME:"} ${f.mimeType}")
                    Text("${if (isArabic) "الحجم:" else "Size:"} ${QuantumFileEngine.formatBytes(f.sizeBytes)}")
                    Text("${if (isArabic) "المخاطر:" else "Risk:"} ${f.riskLevel}")
                    Text(
                        text = "SHA-256: ${f.sha256.take(32)}...",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onReVerifyFile(f)
                    inspectedFile = null
                }) {
                    Text(if (isArabic) "إعادة فحص السلامة" else "Verify SHA-256")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDeleteIndexedFile(f.id)
                    inspectedFile = null
                }) {
                    Text(if (isArabic) "إزالة من الفهرس" else "Remove")
                }
            }
        )
    }
}

@Composable
private fun AutomationSystemTabContent(
    rules: List<AutomationRuleEntity>,
    memories: List<UserMemoryEntity>,
    systemHealth: SystemHealthSnapshot,
    preferences: UserPreferences,
    providerStatusText: String?,
    onToggleRule: (AutomationRuleEntity, Boolean) -> Unit,
    onRunRuleNow: (String) -> Unit,
    onAddMemory: (String, String) -> Unit,
    onToggleMemory: (Long, Boolean) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onSaveProviderConfig: (String, String) -> Unit,
    onTestProvider: (String) -> Unit,
    onRefreshHealth: () -> Unit
) {
    val isArabic = LocalAppStrings.current.isArabic
    val infinity = LocalInfinityColors.current

    var memKey by remember { mutableStateOf("") }
    var memVal by remember { mutableStateOf("") }
    var providerUrl by remember(preferences.customBackendUrl) { mutableStateOf(preferences.customBackendUrl) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Real Automation Rules (WorkManager)
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoMode, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "الأتمتة الخلفية (WorkManager)" else "Smart Automation (WorkManager)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        items(rules, key = { it.id }) { rule ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) rule.nameAr else rule.nameEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) rule.descriptionAr else rule.descriptionEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = rule.isEnabled,
                        onCheckedChange = { onToggleRule(rule, it) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (rule.lastRunMillis > 0L) {
                            "${DateTimeUtils.formatDateTime(rule.lastRunMillis, isArabic)}"
                        } else if (isArabic) "لم يُشغّل بعد" else "Never run yet",
                        style = MaterialTheme.typography.labelSmall,
                        color = infinity.mutedText
                    )
                    OutlinedButton(
                        onClick = { onRunRuleNow(rule.id) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isArabic) "تشغيل الآن" else "Run Now", style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (rule.lastResultSummary.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = rule.lastResultSummary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // User-Controlled AI Memory
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "ذاكرة المساعد (بتحكم المستخدم)" else "User-Controlled AI Memory",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = memKey,
                    onValueChange = { memKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isArabic) "العنوان (مثلاً: اللغة المفضلة)" else "Key (e.g., Preferred language)") },
                    singleLine = true
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = memVal,
                    onValueChange = { memVal = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isArabic) "المعلومة (لا تُدخِل كلمات مرور)" else "Value (never store passwords)") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                GradientGlowButton(
                    text = if (isArabic) "حفظ في الذاكرة" else "Save Memory",
                    onClick = {
                        onAddMemory(memKey, memVal)
                        memKey = ""
                        memVal = ""
                    },
                    enabled = memKey.isNotBlank() && memVal.isNotBlank(),
                    testTag = "memory_save_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                memories.forEach { m ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.memoryKey, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(m.memoryValue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = m.isEnabled, onCheckedChange = { onToggleMemory(m.id, it) })
                        IconButton(onClick = { onDeleteMemory(m.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = infinity.mutedText)
                        }
                    }
                }
            }
        }

        // Multi-Provider AI Backend Architecture (HTTPS Only, Zero Hardcoded Keys)
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "مزودو الذكاء الاصطناعي (HTTPS)" else "Multi-Provider AI Endpoint",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isArabic) {
                        "لا نخزّن أي مفاتيح API داخل التطبيق. استخدم المحرك المحلي، أو اربط خادمك الخاص الآمن عبر HTTPS."
                    } else {
                        "Zero API keys are embedded in the APK. Use on-device ML Kit/local engine or connect your own HTTPS backend proxy."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = preferences.aiProviderMode == "LOCAL_ON_DEVICE",
                        onClick = { onSaveProviderConfig("LOCAL_ON_DEVICE", providerUrl) },
                        label = { Text(if (isArabic) "محلي آمن" else "Local Engine") }
                    )
                    FilterChip(
                        selected = preferences.aiProviderMode == "CUSTOM_HTTPS_BACKEND",
                        onClick = { onSaveProviderConfig("CUSTOM_HTTPS_BACKEND", providerUrl) },
                        label = { Text(if (isArabic) "خادم HTTPS" else "Custom HTTPS") }
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = providerUrl,
                    onValueChange = { providerUrl = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("https://your-backend.example.com/") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onSaveProviderConfig("CUSTOM_HTTPS_BACKEND", providerUrl) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isArabic) "حفظ الرابط" else "Save URL")
                    }
                    OutlinedButton(
                        onClick = { onTestProvider(providerUrl) },
                        enabled = providerUrl.startsWith("https://"),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isArabic) "اختبار الاتصال" else "Ping /health")
                    }
                }
                if (!providerStatusText.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = providerStatusText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // System Health & Privacy Permissions Audit
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = infinity.safeGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "صحة التطبيق وتدقيق الصلاحيات" else "System Health & Privacy Audit",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(onClick = onRefreshHealth) {
                        Text(if (isArabic) "تحديث" else "Refresh")
                    }
                }
                Text(
                    text = "Android ${systemHealth.androidVersion} (API ${systemHealth.sdkInt}) • App ${systemHealth.appVersion}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "${if (isArabic) "الشبكة:" else "Network:"} ${systemHealth.transportLabel} (${if (systemHealth.isOnline) "Online" else "Offline"})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = infinity.safeGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (!systemHealth.usesBroadStoragePermission) {
                            if (isArabic) "صلاحيات التخزين الواسعة: غير مطلوبة ✓ (SAF + Photo Picker فقط)" else "Broad Storage Permissions: None ✓ (SAF + Photo Picker)"
                        } else {
                            if (isArabic) "تحذير: يحتوي التطبيق على صلاحيات تخزين واسعة" else "Warning: broad storage permission declared"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = infinity.safeGreen
                    )
                }
                Spacer(Modifier.height(6.dp))
                systemHealth.declaredPermissions.forEach { p ->
                    Text(
                        text = "• ${p.substringAfterLast('.')}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = infinity.mutedText
                    )
                }
            }
        }
    }
}
