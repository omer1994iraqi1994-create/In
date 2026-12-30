package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppealEntity
import com.example.data.local.CyberScanEntity
import com.example.data.local.SecurityAlertEntity
import com.example.data.local.VisionScanEntity
import com.example.data.ml.ImageComparisonResult
import com.example.data.ml.RealVisionAnalysis
import com.example.data.model.AppealTone
import com.example.data.model.CyberScanResult
import com.example.data.model.GeneratedAppeal
import com.example.data.model.IssueType
import com.example.data.model.ReplyAnalysis
import com.example.data.model.VisionAnalysisResult
import com.example.data.util.FileRiskAssessment
import com.example.data.util.ScamMessageReport
import com.example.data.util.SocialExportReport
import com.example.ui.components.LocalAppStrings
import java.io.File

@Composable
fun ToolsHubScreen(
    activeTab: Int,
    onSelectTab: (Int) -> Unit,
    isAnalyzingVision: Boolean,
    visionResult: VisionAnalysisResult?,
    realVisionData: RealVisionAnalysis?,
    comparisonResult: ImageComparisonResult?,
    enhancedFile: File?,
    visionHistory: List<VisionScanEntity>,
    onAnalyzeScreenshot: (String, String, String) -> Unit,
    onCompareImages: (Uri, Uri) -> Unit,
    onEnhanceImage: (Uri) -> Unit,
    onDeleteVisionScan: (Long) -> Unit,
    isGeneratingAppeal: Boolean,
    generatedAppeal: GeneratedAppeal?,
    isAnalyzingReply: Boolean,
    replyAnalysis: ReplyAnalysis?,
    socialExportReport: SocialExportReport?,
    appealsHistory: List<AppealEntity>,
    prefillPlatformId: String?,
    prefillIssueType: IssueType?,
    onConsumePrefill: () -> Unit,
    onGenerateAppeal: (String, String, IssueType, String, AppealTone, String, Boolean) -> Unit,
    onAnalyzeReply: (String, String) -> Unit,
    onAnalyzeSocialExport: (Context, Uri) -> Unit,
    onDeleteAppeal: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    latestCyberScan: CyberScanResult?,
    scamReport: ScamMessageReport?,
    fileRiskResult: FileRiskAssessment?,
    securityAlerts: List<SecurityAlertEntity>,
    cyberHistory: List<CyberScanEntity>,
    onScanUrl: (String) -> Unit,
    onScanScamMessage: (String) -> Unit,
    onInspectFile: (Uri) -> Unit,
    onResolveAlert: (Long, Boolean) -> Unit,
    onDeleteAlert: (Long) -> Unit,
    onDraftAppealFromVision: (String, IssueType) -> Unit,
    onOpenCaseFromVision: (String, IssueType) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tabs = listOf(strings.tabVision, strings.tabAppeal, strings.tabShield)

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.labTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(10.dp))
            SecondaryTabRow(
                selectedTabIndex = activeTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = activeTab == index,
                        onClick = { onSelectTab(index) },
                        modifier = Modifier.testTag("lab_tab_$index"),
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }
        }

        when (activeTab) {
            0 -> VisionLabContent(
                isAnalyzing = isAnalyzingVision,
                result = visionResult,
                realVisionData = realVisionData,
                comparisonResult = comparisonResult,
                enhancedFile = enhancedFile,
                history = visionHistory,
                onAnalyze = onAnalyzeScreenshot,
                onCompareImages = onCompareImages,
                onEnhanceImage = onEnhanceImage,
                onDeleteScan = onDeleteVisionScan,
                onDraftAppealFromResult = onDraftAppealFromVision,
                onOpenCaseFromResult = onOpenCaseFromVision
            )
            1 -> AppealFactoryContent(
                isGenerating = isGeneratingAppeal,
                generatedAppeal = generatedAppeal,
                isAnalyzingReply = isAnalyzingReply,
                replyAnalysis = replyAnalysis,
                socialExportReport = socialExportReport,
                history = appealsHistory,
                prefillPlatformId = prefillPlatformId,
                prefillIssueType = prefillIssueType,
                onConsumePrefill = onConsumePrefill,
                onGenerateAppeal = onGenerateAppeal,
                onAnalyzeReply = onAnalyzeReply,
                onAnalyzeSocialExport = onAnalyzeSocialExport,
                onDeleteAppeal = onDeleteAppeal,
                onShowMessage = onShowMessage
            )
            else -> CyberShieldContent(
                latestResult = latestCyberScan,
                scamReport = scamReport,
                fileRiskResult = fileRiskResult,
                alerts = securityAlerts,
                history = cyberHistory,
                onScanUrl = onScanUrl,
                onScanScamMessage = onScanScamMessage,
                onInspectFile = onInspectFile,
                onResolveAlert = onResolveAlert,
                onDeleteAlert = onDeleteAlert
            )
        }
    }
}
