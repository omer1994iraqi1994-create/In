package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.IssueType
import com.example.ui.components.InfinityAmbientBackground
import com.example.ui.components.LocalAppStrings
import com.example.ui.screens.CasesScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CreateCaseDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlatformsScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.LocalInfinityColors
import com.example.ui.viewmodel.RecoveryViewModel

private data class NavDest(
    val index: Int,
    val tag: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: (com.example.ui.components.AppStrings) -> String
)

private val destinations = listOf(
    NavDest(0, "nav_home", Icons.Rounded.Home, Icons.Outlined.Home) { it.navHome },
    NavDest(1, "nav_platforms", Icons.Rounded.GridView, Icons.Outlined.GridView) { it.navPlatforms },
    NavDest(2, "nav_lab", Icons.Rounded.Science, Icons.Outlined.Science) { it.navLab },
    NavDest(3, "nav_cases", Icons.Rounded.FolderCopy, Icons.Outlined.FolderCopy) { it.navCases },
    NavDest(4, "nav_chat", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome) { it.navChat }
)

@Composable
fun RecoveryAppRoot(viewModel: RecoveryViewModel) {
    val strings = LocalAppStrings.current
    val infinity = LocalInfinityColors.current

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val cases by viewModel.cases.collectAsStateWithLifecycle()
    val allActions by viewModel.allActions.collectAsStateWithLifecycle()
    val appeals by viewModel.appeals.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val cyberScans by viewModel.cyberScans.collectAsStateWithLifecycle()
    val visionScans by viewModel.visionScans.collectAsStateWithLifecycle()

    val isAnalyzingVision by viewModel.isAnalyzingVision.collectAsStateWithLifecycle()
    val visionResult by viewModel.visionResult.collectAsStateWithLifecycle()
    val isGeneratingAppeal by viewModel.isGeneratingAppeal.collectAsStateWithLifecycle()
    val generatedAppeal by viewModel.generatedAppeal.collectAsStateWithLifecycle()
    val isAnalyzingReply by viewModel.isAnalyzingReply.collectAsStateWithLifecycle()
    val replyAnalysis by viewModel.replyAnalysis.collectAsStateWithLifecycle()
    val latestCyberScan by viewModel.latestCyberScan.collectAsStateWithLifecycle()
    val isChatThinking by viewModel.isChatThinking.collectAsStateWithLifecycle()
    val activeToolTab by viewModel.activeToolTab.collectAsStateWithLifecycle()
    val prefillPlatform by viewModel.prefillAppealPlatform.collectAsStateWithLifecycle()
    val prefillIssue by viewModel.prefillAppealIssue.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableIntStateOf(0) }
    var selectedPlatformId by remember { mutableStateOf<String?>(null) }
    var selectedCaseId by remember { mutableStateOf<Long?>(null) }

    var showCreateCaseDialog by remember { mutableStateOf(false) }
    var createDialogPlatform by remember { mutableStateOf("instagram") }
    var createDialogIssue by remember { mutableStateOf(IssueType.DISABLED) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    InfinityAmbientBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = infinity.glassElevated.copy(alpha = 0.96f),
                            tonalElevation = 8.dp
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentTab == dest.index
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = dest.index },
                                    modifier = Modifier.testTag(dest.tag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label(strings)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label(strings),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = infinity.glassElevated.copy(alpha = 0.94f)
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentTab == dest.index
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = dest.index },
                                    modifier = Modifier.testTag(dest.tag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label(strings)
                                        )
                                    },
                                    label = { Text(dest.label(strings), style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentMod = Modifier.widthIn(max = 720.dp)
                        when (currentTab) {
                            0 -> HomeScreen(
                                cases = cases,
                                appealsCount = appeals.size,
                                scansCount = cyberScans.size,
                                visionCount = visionScans.size,
                                isDarkTheme = prefs.isDarkTheme,
                                onToggleTheme = viewModel::toggleTheme,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onOpenCreateCase = {
                                    createDialogPlatform = "instagram"
                                    createDialogIssue = IssueType.DISABLED
                                    showCreateCaseDialog = true
                                },
                                onOpenToolTab = { tab ->
                                    viewModel.selectToolTab(tab)
                                    currentTab = 2
                                },
                                onOpenChat = { currentTab = 4 },
                                onOpenPlatforms = {
                                    selectedPlatformId = null
                                    currentTab = 1
                                },
                                onOpenCases = {
                                    selectedCaseId = null
                                    currentTab = 3
                                },
                                onSelectPlatform = { id ->
                                    selectedPlatformId = id
                                    currentTab = 1
                                },
                                onSelectCase = { id ->
                                    selectedCaseId = id
                                    currentTab = 3
                                },
                                modifier = contentMod
                            )

                            1 -> PlatformsScreen(
                                selectedPlatformId = selectedPlatformId,
                                onSelectPlatform = { selectedPlatformId = it },
                                onStartCase = { platformId, issue ->
                                    createDialogPlatform = platformId
                                    createDialogIssue = issue
                                    showCreateCaseDialog = true
                                },
                                modifier = contentMod
                            )

                            2 -> ToolsHubScreen(
                                activeTab = activeToolTab,
                                onSelectTab = viewModel::selectToolTab,
                                isAnalyzingVision = isAnalyzingVision,
                                visionResult = visionResult,
                                visionHistory = visionScans,
                                onAnalyzeScreenshot = viewModel::analyzeScreenshot,
                                onDeleteVisionScan = viewModel::deleteVisionScan,
                                isGeneratingAppeal = isGeneratingAppeal,
                                generatedAppeal = generatedAppeal,
                                isAnalyzingReply = isAnalyzingReply,
                                replyAnalysis = replyAnalysis,
                                appealsHistory = appeals,
                                prefillPlatformId = prefillPlatform,
                                prefillIssueType = prefillIssue,
                                onConsumePrefill = viewModel::consumeAppealPrefill,
                                onGenerateAppeal = { p, h, i, l, t, d, truth ->
                                    viewModel.generateAppeal(p, h, i, l, t, d, truth, selectedCaseId)
                                },
                                onAnalyzeReply = viewModel::analyzeSupportReply,
                                onDeleteAppeal = viewModel::deleteAppeal,
                                onShowMessage = { msg ->
                                    // Lightweight snackbar feedback via coroutine inside LaunchedEffect isn't needed if toast flow handles it
                                    viewModel.logToastProxy(msg)
                                },
                                latestCyberScan = latestCyberScan,
                                cyberHistory = cyberScans,
                                onScanUrl = viewModel::scanUrl,
                                onDraftAppealFromVision = { p, i ->
                                    viewModel.handoffToAppeal(p, i)
                                },
                                onOpenCaseFromVision = { p, i ->
                                    createDialogPlatform = p
                                    createDialogIssue = i
                                    showCreateCaseDialog = true
                                },
                                modifier = contentMod
                            )

                            3 -> CasesScreen(
                                cases = cases,
                                allActions = allActions,
                                selectedCaseId = selectedCaseId,
                                onSelectCase = { selectedCaseId = it },
                                assessCase = viewModel::assessCase,
                                onCreateCaseRequested = {
                                    createDialogPlatform = "instagram"
                                    createDialogIssue = IssueType.DISABLED
                                    showCreateCaseDialog = true
                                },
                                onUpdateStatus = viewModel::updateCaseStatus,
                                onToggleEvidence = viewModel::toggleEvidence,
                                onSetReminder = viewModel::setReminder,
                                onLogAction = viewModel::logAction,
                                onExportPdf = viewModel::exportPdfReport,
                                onDeleteCase = viewModel::deleteCase,
                                onDraftAppeal = { p, i ->
                                    viewModel.handoffToAppeal(p, i)
                                    currentTab = 2
                                },
                                modifier = contentMod
                            )

                            4 -> ChatScreen(
                                messages = chatMessages,
                                isThinking = isChatThinking,
                                allowCaseContext = prefs.allowChatCaseContext,
                                activeCase = cases.firstOrNull { it.id == selectedCaseId } ?: cases.firstOrNull(),
                                onToggleCaseContext = viewModel::setChatContextConsent,
                                onSendMessage = viewModel::sendChat,
                                onClearChat = viewModel::clearChat,
                                modifier = contentMod
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateCaseDialog) {
        CreateCaseDialog(
            initialPlatformId = createDialogPlatform,
            initialIssueType = createDialogIssue,
            onDismiss = { showCreateCaseDialog = false },
            onConfirm = { p, h, i, s, e, ph, id, tf, rej, rejText, days ->
                showCreateCaseDialog = false
                viewModel.createCase(p, h, i, s, e, ph, id, tf, rej, rejText, days) { newId ->
                    selectedCaseId = newId
                    currentTab = 3
                }
            }
        )
    }
}
