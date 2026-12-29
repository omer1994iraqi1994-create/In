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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.VisionScanEntity
import com.example.data.model.IssueType
import com.example.data.model.PlatformCatalog
import com.example.data.model.VisionAnalysisResult
import com.example.data.util.DateTimeUtils
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientGlowButton
import com.example.ui.components.LocalAppStrings
import com.example.ui.components.PlatformBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalInfinityColors

@Composable
fun VisionLabContent(
    isAnalyzing: Boolean,
    result: VisionAnalysisResult?,
    history: List<VisionScanEntity>,
    onAnalyze: (imageUri: String, platformId: String, note: String) -> Unit,
    onDeleteScan: (Long) -> Unit,
    onDraftAppealFromResult: (platformId: String, issueType: IssueType) -> Unit,
    onOpenCaseFromResult: (platformId: String, issueType: IssueType) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isArabic = strings.isArabic
    val infinity = LocalInfinityColors.current

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPlatformId by remember { mutableStateOf("instagram") }
    var userNote by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedUri = uri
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
                        drawLine(
                            color = scanColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 5f
                        )
                    }
                }
                if (selectedUri == null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xC007091C))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isArabic) "اختر لقطة شاشة لرسالة التعطيل أو الرفض" else "Pick a suspension or rejection screenshot",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Platform selector + Pick photo + Note input
        item {
            GlassCard {
                Text(
                    text = if (isArabic) "المنصة المرتبطة باللقطة" else "Target Platform",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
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
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = userNote,
                    onValueChange = { userNote = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vision_note_input"),
                    label = {
                        Text(
                            if (isArabic) "ملخص نص الخطأ الظاهر (اختياري)" else "Brief error text visible (optional)"
                        )
                    },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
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
                            Icon(
                                Icons.Rounded.DocumentScanner,
                                contentDescription = null,
                                tint = Color(0xFF070918),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
                if (isAnalyzing) {
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Vision Result Card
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
                                Text(
                                    text = result.issueType.label(isArabic),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = result.confidenceNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = infinity.warnAmber
                                )
                            }
                        }
                        StatusPill(text = if (isArabic) "تجريبي" else "Sample", tint = infinity.warnAmber)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (isArabic) "النص المُستخلص (تجريبي):" else "Extracted Summary (Sample):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = result.extractedSnippet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = result.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = (if (isArabic) "الخطوة الرسمية الموصى بها: " else "Recommended Official Step: ") + result.recommendedAction,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onDraftAppealFromResult(result.platformId, result.issueType) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vision_to_appeal_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "صياغة اعتراض" else "Draft Appeal", style = MaterialTheme.typography.labelMedium)
                        }
                        GradientGlowButton(
                            text = if (isArabic) "فتح قضية" else "Open Case",
                            onClick = { onOpenCaseFromResult(result.platformId, result.issueType) },
                            testTag = "vision_to_case_button",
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
                            Text(
                                text = IssueType.fromId(scan.detectedIssueType).label(isArabic),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = DateTimeUtils.formatDateTime(scan.timestampMillis, isArabic),
                                style = MaterialTheme.typography.labelSmall,
                                color = infinity.mutedText
                            )
                        }
                        IconButton(onClick = { onDeleteScan(scan.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = if (isArabic) "حذف" else "Delete",
                                tint = infinity.mutedText
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = scan.extractedSnippet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
