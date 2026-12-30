package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.VisionScanEntity
import com.example.data.ml.ImageComparisonResult
import com.example.data.ml.RealVisionAnalysis
import com.example.data.model.IssueType
import com.example.data.model.PlatformCatalog
import com.example.data.model.VisionAnalysisResult
import com.example.data.util.DateTimeUtils
import com.example.data.util.ExportEngine
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientGlowButton
import com.example.ui.components.LocalAppStrings
import com.example.ui.components.PlatformBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalInfinityColors
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisionLabContent(
    isAnalyzing: Boolean,
    result: VisionAnalysisResult?,
    realVisionData: RealVisionAnalysis?,
    comparisonResult: ImageComparisonResult?,
    enhancedFile: File?,
    history: List<VisionScanEntity>,
    onAnalyze: (imageUri: String, platformId: String, note: String) -> Unit,
    onCompareImages: (Uri, Uri) -> Unit,
    onEnhanceImage: (Uri) -> Unit,
    onDeleteScan: (Long) -> Unit,
    onDraftAppealFromResult: (platformId: String, issueType: IssueType) -> Unit,
    onOpenCaseFromResult: (platformId: String, issueType: IssueType) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isArabic = strings.isArabic
    val infinity = LocalInfinityColors.current
    val context = LocalContext.current

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var secondCompareUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPlatformId by remember { mutableStateOf("instagram") }
    var userNote by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) selectedUri = uri }

    val comparePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            secondCompareUri = uri
            val first = selectedUri
            if (first != null) onCompareImages(first, uri)
        }
    }

    val scanAnim by rememberInfiniteTransition(label = "scan").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "scan_line"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { AiSampleNoticeBanner() }

        // Hero Preview Frame / Selected Screenshot
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_vision_scanner_1798561608961)
            } else null

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
            ) {
                AsyncImage(
                    model = selectedUri ?: R.drawable.img_vision_scanner_1798561608961,
                    contentDescription = if (isArabic) "لقطة شاشة للتحليل" else "Screenshot for analysis",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (isAnalyzing) {
                    val scanColor = MaterialTheme.colorScheme.secondary
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y = size.height * scanAnim
                        drawRect(Color(0x5506081A))
                        drawLine(color = scanColor, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 5f)
                    }
                }
            }
        }

        // Controls Card
        item {
            GlassCard {
                Text(
                    text = if (isArabic) "محرك ML Kit المحلي (OCR + تعرّف على الأجسام)" else "Real On-Device ML Kit (OCR + Labels)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PlatformCatalog.all, key = { it.id }) { p ->
                        FilterChip(
                            selected = selectedPlatformId == p.id,
                            onClick = { selectedPlatformId = p.id },
                            label = { Text(p.shortName(isArabic), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = userNote,
                    onValueChange = { userNote = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vision_note_input"),
                    label = { Text(if (isArabic) "ملاحظة أو نص خطأ إضافي (اختياري)" else "Additional context/note (optional)") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("vision_pick_photo_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.pickScreenshot, style = MaterialTheme.typography.labelMedium)
                    }
                    GradientGlowButton(
                        text = strings.analyzeNow,
                        onClick = {
                            onAnalyze(selectedUri?.toString() ?: "sample_preview", selectedPlatformId, userNote)
                        },
                        enabled = !isAnalyzing,
                        testTag = "vision_analyze_button",
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(Icons.Rounded.DocumentScanner, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                        }
                    )
                }
                if (selectedUri != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { comparePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Compare, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isArabic) "مقارنة بصورة ثانية" else "Compare Image", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { selectedUri?.let(onEnhanceImage) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isArabic) "تحسين المستند" else "Enhance Doc", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (isAnalyzing) {
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Real ML Kit Object Labels & Quality Metrics
        if (realVisionData != null) {
            item {
                GlassCard(accentBorder = true) {
                    Text(
                        text = if (isArabic) "البيانات البصرية الحقيقية (ML Kit + التحليل المحلي)" else "Real On-Device Visual Telemetry",
                        style = MaterialTheme.typography.titleSmall,
                        color = infinity.safeGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${realVisionData.widthPx}×${realVisionData.heightPx}px • Brightness ${realVisionData.avgBrightness}/255 • Contrast ${realVisionData.contrastScore}% • dHash ${realVisionData.dHashHex}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (realVisionData.labels.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            realVisionData.labels.forEach { (label, conf) ->
                                AssistChip(
                                    onClick = {},
                                    label = { Text("$label ${(conf * 100).toInt()}%", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Two-Image Similarity Comparison Card
        if (comparisonResult != null) {
            item {
                GlassCard(accentBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "نتيجة مقارنة الصور (dHash)" else "Image Similarity Result (dHash)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill(text = "${comparisonResult.similarityPercent}%", tint = MaterialTheme.colorScheme.secondary)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(comparisonResult.verdict, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = "Hamming ${comparisonResult.hammingDistance}/64 • A:${comparisonResult.sizeA} • B:${comparisonResult.sizeB}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = infinity.mutedText
                    )
                }
            }
        }

        // Enhanced Document Output Card
        if (enhancedFile != null) {
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "المستند المحسّن جاهز" else "Enhanced Document Ready",
                                style = MaterialTheme.typography.titleSmall,
                                color = infinity.safeGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = enhancedFile.name,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                                color = infinity.mutedText
                            )
                        }
                        OutlinedButton(onClick = {
                            ExportEngine.exportAndShareFile(
                                context, enhancedFile, "image/png",
                                if (isArabic) "مشاركة المستند المحسّن" else "Share Enhanced Image"
                            )
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isArabic) "مشاركة" else "Share")
                        }
                    }
                }
            }
        }

        // Interpretation Result Card
        if (result != null) {
            item {
                val p = PlatformCatalog.byId(result.platformId)
                GlassCard(accentBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlatformBadge(platform = p, size = 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(result.issueType.label(isArabic), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                Text(result.confidenceNote, style = MaterialTheme.typography.labelSmall, color = infinity.warnAmber)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(result.extractedSnippet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))
                    Text(result.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = (if (isArabic) "الخطوة الرسمية: " else "Official Step: ") + result.recommendedAction,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onDraftAppealFromResult(result.platformId, result.issueType) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "اعتراض" else "Appeal")
                        }
                        GradientGlowButton(
                            text = if (isArabic) "فتح قضية" else "Open Case",
                            onClick = { onOpenCaseFromResult(result.platformId, result.issueType) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Saved History
        if (history.isNotEmpty()) {
            item {
                Text(
                    text = if (isArabic) "سجل تحليلات الرؤية المحفوظة" else "Saved Vision Scans",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            items(history, key = { it.id }) { scan ->
                val p = PlatformCatalog.byId(scan.platformId)
                GlassCard(contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlatformBadge(platform = p, size = 32.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(IssueType.fromId(scan.detectedIssueType).label(isArabic), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(DateTimeUtils.formatDateTime(scan.timestampMillis, isArabic), style = MaterialTheme.typography.labelSmall, color = infinity.mutedText)
                        }
                        IconButton(onClick = { onDeleteScan(scan.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = infinity.mutedText)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(scan.extractedSnippet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                }
            }
        }
    }
}
