package com.example.ui

import android.annotation.SuppressLint
import android.net.Uri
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import com.example.domain.VideoUrlClassifier
import com.example.domain.model.AssessmentMode
import com.example.domain.model.ReviewStatus
import com.example.domain.model.VideoSourceKind
import com.example.ui.components.VideoMiniPlayerBar
import com.example.ui.components.saliganBaseBackground
import com.example.ui.screens.AssessmentResultScreen
import com.example.ui.screens.AssessmentSessionScreen
import com.example.ui.screens.BankAuditScreen
import com.example.ui.screens.CoverageStatsScreen
import com.example.ui.screens.CustomContentScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ItemAnalysisScreen
import com.example.ui.screens.LinkedWebViewScreen
import com.example.ui.screens.MistakeLogScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.SettingsBottomSheet
import com.example.ui.screens.SourcesScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.screens.TopicDetailScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.screens.YouTubeWebViewScreen
import com.example.ui.viewmodel.AssessmentViewModel
import com.example.ui.viewmodel.BankAuditViewModel
import com.example.ui.viewmodel.CustomContentViewModel
import com.example.ui.viewmodel.FlashcardsViewModel
import com.example.ui.viewmodel.HomeViewModel
import com.example.ui.viewmodel.ItemAnalysisViewModel
import com.example.ui.viewmodel.LibraryTab
import com.example.ui.viewmodel.MistakeLogViewModel
import com.example.ui.viewmodel.SaliganViewModelFactory
import com.example.ui.viewmodel.SettingsViewModel
import com.example.ui.viewmodel.SourcesViewModel
import com.example.ui.viewmodel.SyllabusViewModel
import com.example.ui.viewmodel.TopicDetailViewModel
import com.example.ui.viewmodel.VideosViewModel

object SaliganRoutes {
    const val HOME = "home"
    const val SYLLABUS = "syllabus"
    const val PRACTICE = "practice"
    const val SOURCES = "sources"
    const val VIDEOS = "videos"
    const val COVERAGE_STATS = "coverage_stats"
    const val BANK_AUDIT = "bank_audit"
    const val ITEM_ANALYSIS = "item_analysis"
    const val MISTAKE_LOG = "mistake_log"
    const val CUSTOM_CONTENT = "custom_content"
    const val FLASHCARDS = "flashcards"
    const val TOPIC_DETAIL = "topic/{topicId}"
    const val SESSION = "session"
    const val RESULT = "result/{attemptId}"
    const val WEB_VIEW = "webview/{linkId}/{offline}"
    const val YOUTUBE_VIEW = "youtube_view/{videoId}"

    fun topicDetail(topicId: String) = "topic/$topicId"
    fun result(attemptId: Long) = "result/$attemptId"
    fun webView(linkId: Long, offlineMode: Boolean) = "webview/$linkId/$offlineMode"
    fun youtubeViewer(videoId: String) = "youtube_view/${Uri.encode(videoId)}"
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
        route = SaliganRoutes.VIDEOS,
        label = "Videos",
        selectedIcon = Icons.Filled.PlayCircle,
        unselectedIcon = Icons.Outlined.PlayCircle,
        testTag = "nav_videos"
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
fun SaliganApp(
    container: SaliganAppContainer,
    requestedOpenRoute: String? = null,
    onConsumeOpenRoute: () -> Unit = {}
) {
    val factory = SaliganViewModelFactory(
        repository = container.repository,
        sourceTextExtractor = container.sourceTextExtractor,
        sourceStudyGenerator = container.sourceStudyGenerator,
        videoLibraryStore = container.videoLibraryStore,
        videoPlaybackManager = container.videoPlaybackManager,
        sourceFolderStore = container.sourceFolderStore,
        flashcardStatsStore = container.flashcardStatsStore,
        streakPetStore = container.streakPetStore
    )
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val syllabusViewModel: SyllabusViewModel = viewModel(factory = factory)
    val topicDetailViewModel: TopicDetailViewModel = viewModel(factory = factory)
    val assessmentViewModel: AssessmentViewModel = viewModel(factory = factory)
    val sourcesViewModel: SourcesViewModel = viewModel(factory = factory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
    val customContentViewModel: CustomContentViewModel = viewModel(factory = factory)
    val bankAuditViewModel: BankAuditViewModel = viewModel(factory = factory)
    val itemAnalysisViewModel: ItemAnalysisViewModel = viewModel(factory = factory)
    val mistakeLogViewModel: MistakeLogViewModel = viewModel(factory = factory)
    val videosViewModel: VideosViewModel = viewModel(factory = factory)
    val flashcardsViewModel: FlashcardsViewModel = viewModel(factory = factory)

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, container) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> container.videoPlaybackManager.connect()
                Lifecycle.Event.ON_STOP -> container.videoPlaybackManager.disconnect()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            container.videoPlaybackManager.disconnect()
        }
    }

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

    LaunchedEffect(requestedOpenRoute, isLoading) {
        if (!isLoading && requestedOpenRoute == SaliganRoutes.VIDEOS) {
            videosViewModel.expandPlayer()
            navigateTopLevel(SaliganRoutes.VIDEOS)
            onConsumeOpenRoute()
        }
    }

    val videoPlaybackState by container.videoPlaybackManager.playbackState.collectAsStateWithLifecycle()
    val showMiniPlayer = videoPlaybackState.activeVideo != null &&
        videoPlaybackState.activeVideo?.kind != VideoSourceKind.YOUTUBE &&
        !(currentRoute == SaliganRoutes.VIDEOS && videoPlaybackState.isPlayerExpanded) &&
        currentRoute != SaliganRoutes.YOUTUBE_VIEW

    val isDark = com.example.ui.theme.LocalIsSaliganDark.current
    val navBarColors = NavigationBarItemDefaults.colors(
        selectedIconColor = if (isDark) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
        selectedTextColor = if (isDark) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
        indicatorColor = if (isDark) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    val navRailColors = NavigationRailItemDefaults.colors(
        selectedIconColor = if (isDark) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
        selectedTextColor = if (isDark) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
        indicatorColor = if (isDark) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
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
                if (!useNavRail && (showMiniPlayer || showTopLevelChrome)) {
                    Column(
                        modifier = if (!showTopLevelChrome) Modifier.navigationBarsPadding() else Modifier
                    ) {
                        if (showMiniPlayer) {
                            VideoMiniPlayerBar(
                                playbackState = videoPlaybackState,
                                onExpand = {
                                    videosViewModel.expandPlayer()
                                    if (currentRoute != SaliganRoutes.VIDEOS) {
                                        navigateTopLevel(SaliganRoutes.VIDEOS)
                                    }
                                },
                                onTogglePlayPause = videosViewModel::togglePlayPause,
                                onDismiss = videosViewModel::stopAndDismissPlayer
                            )
                        }
                        if (showTopLevelChrome) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                tonalElevation = 0.dp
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
                    }
                }
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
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
                    VerticalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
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
                            onStartPractice = { navigateTopLevel(SaliganRoutes.PRACTICE) },
                            onOpenLearn = { navigateTopLevel(SaliganRoutes.SYLLABUS) },
                            onOpenFlashcards = { navController.navigate(SaliganRoutes.FLASHCARDS) },
                            onOpenAttemptResult = { attemptId ->
                                navController.navigate(SaliganRoutes.result(attemptId))
                            },
                            onOpenLinkedAppWebView = { linkId, offlineMode ->
                                navController.navigate(SaliganRoutes.webView(linkId, offlineMode))
                            },
                            onEnsureGurongPinoyLink = homeViewModel::ensureGurongPinoyLink,
                            onSaveGurongPinoyLink = homeViewModel::saveGurongPinoyLink,
                            onClaimStreakMilestone = homeViewModel::claimStreakMilestone,
                            onFeedStreakPet = homeViewModel::feedStreakPet,
                            onPetStreakCompanion = homeViewModel::petStreakCompanion,
                            onBuyOrEquipPetAccessory = homeViewModel::buyOrEquipPetAccessory
                        )
                    }

                    composable(SaliganRoutes.SYLLABUS) {
                        val state by syllabusViewModel.uiState.collectAsStateWithLifecycle()
                        SyllabusScreen(
                            state = state,
                            onSearchQueryChange = syllabusViewModel::onSearchQueryChange,
                            onFilterChange = syllabusViewModel::onFilterChange,
                            onOpenTopic = { topicId ->
                                navController.navigate(SaliganRoutes.topicDetail(topicId))
                            },
                            onToggleTopicBookmark = syllabusViewModel::toggleTopicBookmark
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

                    composable(SaliganRoutes.FLASHCARDS) {
                        val flashcardsState by flashcardsViewModel.uiState.collectAsStateWithLifecycle()
                        FlashcardsScreen(
                            state = flashcardsState,
                            onBack = { navController.popBackStack() },
                            onSelectComponent = flashcardsViewModel::selectComponent,
                            onSetSprintSize = flashcardsViewModel::setSprintSize,
                            onShuffle = flashcardsViewModel::shuffleDeck,
                            onFlipCard = flashcardsViewModel::flipCard,
                            onRevealHint = flashcardsViewModel::revealHint,
                            onSelectChoice = flashcardsViewModel::selectTwoOptionChoice,
                            onRateCard = flashcardsViewModel::rateCard,
                            onStartNewSprint = flashcardsViewModel::startNewSprint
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
                            },
                            onSaveScrollPosition = topicDetailViewModel::saveScrollPosition,
                            onSetCheckpointPassed = topicDetailViewModel::setCheckpointPassed,
                            onSynthesizeDeepAnalysis = topicDetailViewModel::synthesizeDeepAnalysis,
                            onAppendToNote = topicDetailViewModel::appendToPersonalNote,
                            onDismissSynthesisError = topicDetailViewModel::dismissSynthesisError,
                            onOpenRelatedModule = { moduleId ->
                                navController.navigate(SaliganRoutes.topicDetail(moduleId))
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
                            },
                            onOpenMistakeLog = {
                                navController.navigate(SaliganRoutes.MISTAKE_LOG)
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

                    composable(SaliganRoutes.MISTAKE_LOG) {
                        val mistakeState by mistakeLogViewModel.uiState.collectAsStateWithLifecycle()
                        MistakeLogScreen(
                            state = mistakeState,
                            onBack = { navController.popBackStack() },
                            onSelectComponent = mistakeLogViewModel::setComponentFilter,
                            onSelectSubject = mistakeLogViewModel::setSubjectFilter,
                            onSelectReasonFilter = mistakeLogViewModel::setReasonFilter,
                            onClearFilters = mistakeLogViewModel::clearFilters,
                            onSaveMistakeReflection = mistakeLogViewModel::saveMistakeReflection,
                            onOpenTopic = { topicId ->
                                navController.navigate(SaliganRoutes.topicDetail(topicId))
                            }
                        )
                    }

                    composable(SaliganRoutes.SESSION) {
                        AssessmentSessionScreen(
                            state = sessionState,
                            onSelectAnswer = assessmentViewModel::selectAnswer,
                            onLockAnswer = assessmentViewModel::lockAnswer,
                            onViewRationale = assessmentViewModel::viewRationale,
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
                        val attemptLogs by assessmentViewModel.observeAttemptLogsByExamId(attemptId)
                            .collectAsStateWithLifecycle(initialValue = emptyList())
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
                            weightedSummary = weightedSummary,
                            attemptLogs = attemptLogs,
                            onSaveMistakeReflection = assessmentViewModel::saveMistakeReflection,
                            onOpenMistakeLog = {
                                navController.navigate(SaliganRoutes.MISTAKE_LOG)
                            }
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
                            onSetConflictMode = sourcesViewModel::setConflictMode,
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
                            onClearStatusMessage = sourcesViewModel::clearStatusMessage,
                            onExtractSourceText = sourcesViewModel::extractTextFromSource,
                            onCancelSourceExtraction = sourcesViewModel::cancelSourceExtraction,
                            onUpdateExtractedPageText = sourcesViewModel::updateExtractedPageText,
                            onSaveExtractedText = sourcesViewModel::saveEditedExtractedText,
                            onDismissExtractedPreview = sourcesViewModel::dismissExtractedPreview,
                            onGenerateReviewerFromPreview = sourcesViewModel::generateReviewerFromPreview,
                            onGenerateReviewerFromSource = sourcesViewModel::generateReviewerFromSource,
                            onCancelReviewerGeneration = sourcesViewModel::cancelReviewerGeneration,
                            onDismissGenerationSummary = sourcesViewModel::dismissGenerationSummary,
                            onDismissExtractionOrGenerationError = sourcesViewModel::dismissExtractionOrGenerationError,
                            onApproveImportedQuestion = sourcesViewModel::approveImportedQuestion,
                            onRejectImportedQuestion = sourcesViewModel::rejectImportedQuestion,
                            onApproveImportedLesson = sourcesViewModel::approveImportedLesson,
                            onRejectImportedLesson = sourcesViewModel::rejectImportedLesson,
                            onSelectContentReviewFilter = sourcesViewModel::selectContentReviewFilter,
                            onOpenNeedsReviewQueue = sourcesViewModel::openNeedsReviewQueue,
                            onDismissNeedsReviewQueue = sourcesViewModel::dismissNeedsReviewQueue,
                            onSelectQueueFilter = sourcesViewModel::selectQueueFilter,
                            onToggleQueueLessonSelection = sourcesViewModel::toggleQueueLessonSelection,
                            onToggleQueueQuestionSelection = sourcesViewModel::toggleQueueQuestionSelection,
                            onSelectAllInQueue = sourcesViewModel::selectAllInQueue,
                            onClearQueueSelection = sourcesViewModel::clearQueueSelection,
                            onBulkApproveQueue = {
                                sourcesViewModel.bulkUpdateSelectedReviewStatus(ReviewStatus.APPROVED)
                            },
                            onBulkRejectQueue = {
                                sourcesViewModel.bulkUpdateSelectedReviewStatus(ReviewStatus.REJECTED)
                            },
                            onBulkApproveAllPendingInQueue = sourcesViewModel::bulkApproveAllPendingInQueue,
                            onOpenPasteTextDialog = sourcesViewModel::openPasteTextDialog,
                            onDismissPasteTextDialog = sourcesViewModel::dismissPasteTextDialog,
                            onImportPastedTextAndExtract = sourcesViewModel::importPastedTextAndExtract,
                            onImportPastedTextAndGenerate = sourcesViewModel::importPastedTextAndGenerate,
                            onSelectFolder = sourcesViewModel::selectFolder,
                            onConfirmPendingSourceUpload = sourcesViewModel::confirmPendingSourceUpload,
                            onDismissPendingSourceUpload = sourcesViewModel::dismissPendingSourceUpload,
                            onChangeSourceFolder = sourcesViewModel::setSourceFolder
                        )
                    }

                    composable(SaliganRoutes.VIDEOS) {
                        val videosState by videosViewModel.uiState.collectAsStateWithLifecycle()
                        val activityContext = LocalContext.current
                        VideosScreen(
                            state = videosState,
                            onSearchQueryChange = videosViewModel::onSearchQueryChange,
                            onSelectComponentFilter = videosViewModel::onSelectComponentFilter,
                            onSelectKindFilter = videosViewModel::onSelectKindFilter,
                            onToggleOnlyBookmarked = videosViewModel::toggleOnlyBookmarked,
                            onToggleOnlyOffline = videosViewModel::toggleOnlyOffline,
                            onAddLocalVideo = videosViewModel::addLocalVideo,
                            onOpenAddUrlDialog = videosViewModel::openAddUrlDialog,
                            onStartEditVideo = videosViewModel::startEditVideo,
                            onDismissAddEditDialog = videosViewModel::dismissAddEditDialog,
                            onSaveVideoDialog = videosViewModel::saveVideoDialog,
                            onRequestDeleteVideo = videosViewModel::requestDeleteVideo,
                            onDismissDeleteVideo = videosViewModel::dismissDeleteVideo,
                            onConfirmDeleteVideo = videosViewModel::confirmDeleteVideo,
                            onToggleBookmark = videosViewModel::toggleBookmark,
                            onToggleWatched = videosViewModel::toggleWatched,
                            onMakeOffline = videosViewModel::makeVideoOffline,
                            onCancelOfflineDownload = videosViewModel::cancelOfflineDownload,
                            onRemoveOfflineCopy = videosViewModel::removeOfflineCopy,
                            onPlayVideo = { video ->
                                if (video.kind == VideoSourceKind.YOUTUBE ||
                                    VideoUrlClassifier.isYouTubeUrl(video.sourceUri)
                                ) {
                                    if (videoPlaybackState.isPlaying) {
                                        videosViewModel.togglePlayPause()
                                    }
                                    navController.navigate(SaliganRoutes.youtubeViewer(video.id))
                                } else {
                                    videosViewModel.onPlayVideo(activityContext, video)
                                }
                            },
                            onTogglePlayPause = videosViewModel::togglePlayPause,
                            onSeekBy = videosViewModel::seekBy,
                            onSetPlaybackSpeed = videosViewModel::setPlaybackSpeed,
                            onExpandPlayer = videosViewModel::expandPlayer,
                            onMinimizePlayer = videosViewModel::minimizePlayer,
                            onStopAndDismissPlayer = videosViewModel::stopAndDismissPlayer,
                            onClearPlaybackError = videosViewModel::clearPlaybackError,
                            onClearStatusMessage = videosViewModel::clearStatusMessage,
                            onNotifyMessage = videosViewModel::setStatusMessage
                        )
                    }

                    composable(
                        route = SaliganRoutes.YOUTUBE_VIEW,
                        arguments = listOf(
                            navArgument("videoId") { type = NavType.StringType }
                        )
                    ) { entry ->
                        val videoId = entry.arguments?.getString("videoId").orEmpty()
                        val targetVideo = remember(videoId) { videosViewModel.findVideoById(videoId) }
                        val activityContext = LocalContext.current
                        YouTubeWebViewScreen(
                            video = targetVideo,
                            onClose = { navController.popBackStack() },
                            onOpenExternal = {
                                if (targetVideo != null) {
                                    videosViewModel.openYouTubeExternally(activityContext, targetVideo)
                                }
                            }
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
                            onClose = { navController.popBackStack() },
                            onMakeVideoUrlOffline = { videoUrl, title ->
                                videosViewModel.saveVideoLinkAndMakeOffline(videoUrl, title)
                            }
                        )
                    }
                }

                if (useNavRail && showMiniPlayer) {
                    VideoMiniPlayerBar(
                        playbackState = videoPlaybackState,
                        onExpand = {
                            videosViewModel.expandPlayer()
                            if (currentRoute != SaliganRoutes.VIDEOS) {
                                navigateTopLevel(SaliganRoutes.VIDEOS)
                            }
                        },
                        onTogglePlayPause = videosViewModel::togglePlayPause,
                        onDismiss = videosViewModel::stopAndDismissPlayer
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
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Saligan",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "BLEPT Professional Reviewer",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
                strokeWidth = 3.dp
            )
        }
    }
}
