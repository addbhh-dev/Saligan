package com.example.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.SaliganAppContainer
import com.example.domain.model.AssessmentMode
import com.example.ui.components.saliganBaseBackground
import com.example.ui.screens.AssessmentResultScreen
import com.example.ui.screens.AssessmentSessionScreen
import com.example.ui.screens.BankAuditScreen
import com.example.ui.screens.CoverageStatsScreen
import com.example.ui.screens.CustomContentScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ItemAnalysisScreen
import com.example.ui.screens.LinkedWebViewScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.SettingsBottomSheet
import com.example.ui.screens.SourcesScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.screens.TopicDetailScreen
import com.example.ui.viewmodel.AssessmentViewModel
import com.example.ui.viewmodel.BankAuditViewModel
import com.example.ui.viewmodel.CustomContentViewModel
import com.example.ui.viewmodel.HomeViewModel
import com.example.ui.viewmodel.ItemAnalysisViewModel
import com.example.ui.viewmodel.LibraryTab
import com.example.ui.viewmodel.SaliganViewModelFactory
import com.example.ui.viewmodel.SettingsViewModel
import com.example.ui.viewmodel.SourcesViewModel
import com.example.ui.viewmodel.SyllabusViewModel
import com.example.ui.viewmodel.TopicDetailViewModel

object SaliganRoutes {
    const val HOME = "home"
    const val SYLLABUS = "syllabus"
    const val PRACTICE = "practice"
    const val SOURCES = "sources"
    const val COVERAGE_STATS = "coverage_stats"
    const val BANK_AUDIT = "bank_audit"
    const val ITEM_ANALYSIS = "item_analysis"
    const val CUSTOM_CONTENT = "custom_content"
    const val TOPIC_DETAIL = "topic/{topicId}"
    const val SESSION = "session"
    const val RESULT = "result/{attemptId}"
    const val WEB_VIEW = "webview/{linkId}/{offline}"

    fun topicDetail(topicId: String) = "topic/$topicId"
    fun result(attemptId: Long) = "result/$attemptId"
    fun webView(linkId: Long, offlineMode: Boolean) = "webview/$linkId/$offlineMode"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = SaliganRoutes.HOME,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = SaliganRoutes.SYLLABUS,
        label = "Learn",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_syllabus"
    ),
    TopLevelDestination(
        route = SaliganRoutes.PRACTICE,
        label = "Practice",
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_practice"
    ),
    TopLevelDestination(
        route = SaliganRoutes.SOURCES,
        label = "Sources",
        selectedIcon = Icons.Filled.LibraryBooks,
        unselectedIcon = Icons.Outlined.LibraryBooks,
        testTag = "nav_sources"
    )
)

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun SaliganApp(container: SaliganAppContainer) {
    val factory = SaliganViewModelFactory(container.repository)
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val syllabusViewModel: SyllabusViewModel = viewModel(factory = factory)
    val topicDetailViewModel: TopicDetailViewModel = viewModel(factory = factory)
    val assessmentViewModel: AssessmentViewModel = viewModel(factory = factory)
    val sourcesViewModel: SourcesViewModel = viewModel(factory = factory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
    val customContentViewModel: CustomContentViewModel = viewModel(factory = factory)
    val bankAuditViewModel: BankAuditViewModel = viewModel(factory = factory)
    val itemAnalysisViewModel: ItemAnalysisViewModel = viewModel(factory = factory)

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var showTopLevelChrome = currentRoute in topLevelDestinations.map { it.route }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        container.repository.syncCustomContentCache()
        kotlinx.coroutines.delay(800)
        isLoading = false
    }

    if (isLoading) {
        StartupLoadingScreen()
        return
    }

    val sessionState by assessmentViewModel.sessionState.collectAsStateWithLifecycle()
    LaunchedEffect(sessionState.completedAttemptId) {
        val completedId = sessionState.completedAttemptId
        if (completedId != null) {
            assessmentViewModel.clearCompletedNavigation()
            navController.navigate(SaliganRoutes.result(completedId)) {
                popUpTo(SaliganRoutes.SESSION) { inclusive = true }
            }
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navBarColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    val navRailColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .saliganBaseBackground()
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = if (showTopLevelChrome) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopLevelChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f)
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = navBarColors,
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            },
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = navRailColors,
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = SaliganRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(SaliganRoutes.HOME) {
                        val state by homeViewModel.homeUiState.collectAsStateWithLifecycle()
                        HomeScreen(
                            state = state,
                            onOpenSettings = { showSettingsSheet = true },
                            onContinueActivity = { activity ->
                                if (activity.isPractice && activity.attemptId > 0L) {
                                    navController.navigate(SaliganRoutes.result(activity.attemptId))
                                } else if (activity.isPractice) {
                                    navigateTopLevel(SaliganRoutes.PRACTICE)
                                } else {
                                    navController.navigate(SaliganRoutes.topicDetail(activity.targetId))
                                }
                            },
                            onOpenWeakArea = { domainId ->
                                assessmentViewModel.startPracticeDrill(domainId = domainId, itemCount = 15)
                                navController.navigate(SaliganRoutes.SESSION)
                            },
                            onStartPractice = { navigateTopLevel(SaliganRoutes.PRACTICE) }
                        )
                    }

                    composable(SaliganRoutes.SYLLABUS) {
                        val state by syllabusViewModel.uiState.collectAsStateWithLifecycle()
                        SyllabusScreen(
                            state = state,
                            onSearchQueryChange = syllabusViewModel::onSearchQueryChange,
                            onFilterChange = syllabusViewModel::onFilterChange,
                            onToggleDomain = syllabusViewModel::toggleDomainExpanded,
                            onOpenTopic = { topicId ->
                                navController.navigate(SaliganRoutes.topicDetail(topicId))
                            },
                            onToggleTopicBookmark = syllabusViewModel::toggleTopicBookmark,
                            onOpenCoverageStats = {
                                navController.navigate(SaliganRoutes.COVERAGE_STATS)
                            }
                        )
                    }

                    composable(SaliganRoutes.COVERAGE_STATS) {
                        val statsState by homeViewModel.coverageStatsUiState.collectAsStateWithLifecycle()
                        CoverageStatsScreen(
                            state = statsState,
                            onBack = { navController.popBackStack() },
                            onOpenSyllabus = {
                                navController.popBackStack()
                                navigateTopLevel(SaliganRoutes.SYLLABUS)
                            },
                            onOpenAttemptResult = { attemptId ->
                                navController.navigate(SaliganRoutes.result(attemptId))
                            }
                        )
                    }

                    composable(
                        route = SaliganRoutes.TOPIC_DETAIL,
                        arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                    ) { entry ->
                        val topicId = entry.arguments?.getString("topicId").orEmpty()
                        LaunchedEffect(topicId) {
                            topicDetailViewModel.loadTopic(topicId)
                        }
                        val state by topicDetailViewModel.uiState.collectAsStateWithLifecycle()
                        TopicDetailScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onToggleReviewed = topicDetailViewModel::toggleReviewed,
                            onToggleBookmark = topicDetailViewModel::toggleBookmark,
                            onSaveNote = topicDetailViewModel::savePersonalNote,
                            onDrillTopic = { id ->
                                assessmentViewModel.startPracticeDrill(topicId = id, itemCount = 10)
                                navController.navigate(SaliganRoutes.SESSION)
                            }
                        )
                    }

                    composable(SaliganRoutes.PRACTICE) {
                        val state by assessmentViewModel.hubState.collectAsStateWithLifecycle()
                        PracticeHubScreen(
                            state = state,
                            onToggleComponentAll = assessmentViewModel::toggleComponentAll,
                            onToggleSubjectArea = assessmentViewModel::toggleSubjectArea,
                            onSelectAllForMode = assessmentViewModel::selectAllForMode,
                            onClearSelectionForMode = assessmentViewModel::clearSelectionForMode,
                            onStartDrill = { selectedAreaIds, itemCount, onlyBookmarked, onlyWeakest ->
                                assessmentViewModel.startPracticeDrill(
                                    selectedAreaIds = selectedAreaIds,
                                    onlyBookmarked = onlyBookmarked,
                                    onlyWeakest = onlyWeakest,
                                    itemCount = itemCount
                                )
                                navController.navigate(SaliganRoutes.SESSION)
                            },
                            onStartQuiz = { selectedAreaIds, itemCount ->
                                assessmentViewModel.startFocusedQuiz(
                                    selectedAreaIds = selectedAreaIds,
                                    itemCount = itemCount
                                )
                                navController.navigate(SaliganRoutes.SESSION)
                            },
                            onStartMockExam = { preset, selectedAreaIds ->
                                assessmentViewModel.startMockExam(
                                    preset = preset,
                                    selectedAreaIds = selectedAreaIds
                                )
                                navController.navigate(SaliganRoutes.SESSION)
                            },
                            onOpenAttemptResult = { attemptId ->
                                navController.navigate(SaliganRoutes.result(attemptId))
                            },
                            onOpenBankAudit = {
                                navController.navigate(SaliganRoutes.BANK_AUDIT)
                            },
                            onOpenItemAnalysis = {
                                navController.navigate(SaliganRoutes.ITEM_ANALYSIS)
                            }
                        )
                    }

                    composable(SaliganRoutes.ITEM_ANALYSIS) {
                        val analysisState by itemAnalysisViewModel.uiState.collectAsStateWithLifecycle()
                        ItemAnalysisScreen(
                            state = analysisState,
                            onBack = { navController.popBackStack() },
                            onSetModeFilter = itemAnalysisViewModel::setModeFilter,
                            onSetTimeFilter = itemAnalysisViewModel::setTimeFilter,
                            onSetSearchQuery = itemAnalysisViewModel::setSearchQuery,
                            onSetFlagFilter = itemAnalysisViewModel::setFlagFilter,
                            onSetSortOption = itemAnalysisViewModel::setSortOption,
                            onSetActiveTab = itemAnalysisViewModel::setActiveTab,
                            onOpenItemDetail = itemAnalysisViewModel::openItemDetail,
                            onDismissItemDetail = itemAnalysisViewModel::dismissItemDetail,
                            onToggleBookmark = itemAnalysisViewModel::toggleBookmark,
                            onEditQuestion = { entity ->
                                customContentViewModel.editQuestion(entity)
                                navController.navigate(SaliganRoutes.CUSTOM_CONTENT)
                            },
                            onDrillTopic = { domainId, topicId ->
                                assessmentViewModel.startPracticeDrill(
                                    domainId = domainId,
                                    topicId = topicId,
                                    itemCount = 15
                                )
                                navController.navigate(SaliganRoutes.SESSION)
                            },
                            onStartDrill = {
                                assessmentViewModel.startPracticeDrill(itemCount = 15)
                                navController.navigate(SaliganRoutes.SESSION)
                            }
                        )
                    }

                    composable(SaliganRoutes.BANK_AUDIT) {
                        val auditState by bankAuditViewModel.uiState.collectAsStateWithLifecycle()
                        BankAuditScreen(
                            state = auditState,
                            onBack = { navController.popBackStack() },
                            onToggleWarningCategory = bankAuditViewModel::toggleWarningCategory,
                            onSelectComponentFilter = bankAuditViewModel::selectComponentFilter,
                            onOpenFlaggedItem = bankAuditViewModel::openFlaggedItem,
                            onDismissFlaggedItem = bankAuditViewModel::dismissFlaggedItem,
                            onEditImportedQuestion = { entity ->
                                customContentViewModel.editQuestion(entity)
                                navController.navigate(SaliganRoutes.CUSTOM_CONTENT)
                            },
                            onCloneBuiltInQuestion = { question ->
                                customContentViewModel.cloneBuiltInQuestion(question)
                                navController.navigate(SaliganRoutes.CUSTOM_CONTENT)
                            }
                        )
                    }

                    composable(SaliganRoutes.CUSTOM_CONTENT) {
                        val customState by customContentViewModel.uiState.collectAsStateWithLifecycle()
                        CustomContentScreen(
                            state = customState,
                            viewModel = customContentViewModel,
                            onSavedAndExit = { message ->
                                sourcesViewModel.setStatusMessage(message)
                                navController.popBackStack()
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(SaliganRoutes.SESSION) {
                        AssessmentSessionScreen(
                            state = sessionState,
                            onSelectAnswer = assessmentViewModel::selectAnswer,
                            onGoToQuestion = assessmentViewModel::goToQuestion,
                            onNextQuestion = assessmentViewModel::nextQuestion,
                            onPreviousQuestion = assessmentViewModel::previousQuestion,
                            onToggleFlag = assessmentViewModel::toggleFlagQuestion,
                            onToggleBookmark = assessmentViewModel::toggleBookmarkQuestion,
                            onTogglePause = assessmentViewModel::togglePause,
                            onSubmit = assessmentViewModel::submitAssessment,
                            onAbandon = {
                                assessmentViewModel.abandonSession()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = SaliganRoutes.RESULT,
                        arguments = listOf(navArgument("attemptId") { type = NavType.LongType })
                    ) { entry ->
                        val attemptId = entry.arguments?.getLong("attemptId") ?: 0L
                        val attempt by assessmentViewModel.observeAttemptById(attemptId)
                            .collectAsStateWithLifecycle(initialValue = null)
                        val hubState by assessmentViewModel.hubState.collectAsStateWithLifecycle()
                        val weightedSummary = remember(attempt) {
                            attempt?.takeIf { it.mode == AssessmentMode.MOCK_EXAM }
                                ?.let { assessmentViewModel.computeMockWeightedSummary(it) }
                        }

                        AssessmentResultScreen(
                            attempt = attempt,
                            questionStats = hubState.questionStats,
                            onToggleBookmark = assessmentViewModel::toggleBookmarkById,
                            onBack = { navController.popBackStack() },
                            weightedSummary = weightedSummary
                        )
                    }

                    composable(SaliganRoutes.SOURCES) {
                        val state by sourcesViewModel.uiState.collectAsStateWithLifecycle()
                        SourcesScreen(
                            state = state,
                            onSelectTab = sourcesViewModel::selectTab,
                            onSelectCategory = sourcesViewModel::selectCategory,
                            onSearchQueryChange = sourcesViewModel::onSearchQueryChange,
                            onToggleSourceBookmark = sourcesViewModel::toggleSourceBookmark,
                            onToggleQuestionBookmark = sourcesViewModel::toggleQuestionBookmark,
                            onToggleTopicBookmark = sourcesViewModel::toggleTopicBookmark,
                            onOpenTopic = { topicId ->
                                navController.navigate(SaliganRoutes.topicDetail(topicId))
                            },
                            onSaveLinkedApp = sourcesViewModel::saveLinkedApp,
                            onDeleteLinkedApp = sourcesViewModel::deleteLinkedApp,
                            onMoveLinkedAppUp = sourcesViewModel::moveLinkedAppUp,
                            onMoveLinkedAppDown = sourcesViewModel::moveLinkedAppDown,
                            onDeleteSavedPdf = sourcesViewModel::deleteSavedPdf,
                            onResolvePdfFile = sourcesViewModel::pdfFileFor,
                            onOpenLinkedAppWebView = { linkId, offlineMode ->
                                navController.navigate(SaliganRoutes.webView(linkId, offlineMode))
                            },
                            onPickSourceFile = sourcesViewModel::handlePickedSourceFile,
                            onPickContentJson = { name, rawJson ->
                                sourcesViewModel.inspectContentJson(rawJson, name)
                            },
                            onSetReplaceDuplicates = sourcesViewModel::setReplaceDuplicates,
                            onConfirmContentImport = sourcesViewModel::confirmContentImport,
                            onDismissContentImportDialog = sourcesViewModel::dismissContentImportDialog,
                            onSwitchToBackupImporter = { rawJson ->
                                sourcesViewModel.dismissContentImportDialog()
                                settingsViewModel.prepareBackupRestoreFromSources(rawJson)
                                showSettingsSheet = true
                            },
                            onDeleteImportedSource = sourcesViewModel::deleteImportedSource,
                            onNewQuestion = {
                                customContentViewModel.startNewQuestion()
                                navController.navigate(SaliganRoutes.CUSTOM_CONTENT)
                            },
                            onNewModule = {
                                customContentViewModel.startNewLesson()
                                navController.navigate(SaliganRoutes.CUSTOM_CONTENT)
                            },
                            onEditImportedLesson = { lesson ->
                                customContentViewModel.editLesson(lesson)
                                navController.navigate(SaliganRoutes.CUSTOM_CONTENT)
                            },
                            onDuplicateImportedLesson = { lesson ->
                                customContentViewModel.duplicateLesson(lesson)
                                navController.navigate(SaliganRoutes.CUSTOM_CONTENT)
                            },
                            onRequestDeleteImportedLesson = sourcesViewModel::requestDeleteImportedLesson,
                            onEditImportedQuestion = { question ->
                                customContentViewModel.editQuestion(question)
                                navController.navigate(SaliganRoutes.CUSTOM_CONTENT)
                            },
                            onDuplicateImportedQuestion = { question ->
                                customContentViewModel.duplicateQuestion(question)
                                navController.navigate(SaliganRoutes.CUSTOM_CONTENT)
                            },
                            onRequestDeleteImportedQuestion = sourcesViewModel::requestDeleteImportedQuestion,
                            onConfirmDeleteImportedContent = sourcesViewModel::confirmDeleteImportedContent,
                            onDismissDeleteImportedContent = sourcesViewModel::dismissDeleteImportedContent,
                            onResolveImportedFile = sourcesViewModel::importedSourceFileFor,
                            onClearStatusMessage = sourcesViewModel::clearStatusMessage
                        )
                    }

                    composable(
                        route = SaliganRoutes.WEB_VIEW,
                        arguments = listOf(
                            navArgument("linkId") { type = NavType.LongType },
                            navArgument("offline") { type = NavType.BoolType }
                        )
                    ) { entry ->
                        val linkId = entry.arguments?.getLong("linkId") ?: 0L
                        val offlineMode = entry.arguments?.getBoolean("offline") ?: false
                        LinkedWebViewScreen(
                            linkId = linkId,
                            initialOfflineMode = offlineMode,
                            repository = container.repository,
                            offlineStorage = container.offlinePageStorage,
                            onClose = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
        SettingsBottomSheet(
            state = settingsState,
            viewModel = settingsViewModel,
            onDismiss = { showSettingsSheet = false },
            onOpenCoverageStats = {
                navController.navigate(SaliganRoutes.COVERAGE_STATS)
            },
            onOpenContentImporter = { fileName, rawJson ->
                sourcesViewModel.selectTab(LibraryTab.CURATED_SOURCES)
                navigateTopLevel(SaliganRoutes.SOURCES)
                sourcesViewModel.inspectContentJson(rawJson, fileName)
            }
        )
    }
}

@Composable
fun StartupLoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF000000),
                        Color(0xFF2B2F36),
                        Color(0xFF1B3B73)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Saligan",
                style = MaterialTheme.typography.displaySmall,
                color = com.example.ui.theme.SoftWhiteText,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "BLEPT Professional Reviewer",
                style = MaterialTheme.typography.titleMedium,
                color = com.example.ui.theme.MutedBlueGray
            )
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator(
                color = com.example.ui.theme.PastelBluePrimary,
                modifier = Modifier.size(48.dp),
                strokeWidth = 4.dp
            )
        }
    }
}
