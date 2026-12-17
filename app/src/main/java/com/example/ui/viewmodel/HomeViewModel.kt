package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.FlashcardLifetimeStats
import com.example.data.local.FlashcardStatsStore
import com.example.data.local.LinkOpenTarget
import com.example.data.local.LinkedAppEntity
import com.example.data.local.SourceFolderStore
import com.example.data.local.StreakPetState
import com.example.data.local.StreakPetStore
import com.example.data.local.VideoLibraryStore
import com.example.data.repository.ExamAttemptSummary
import com.example.data.repository.SaliganRepository
import com.example.data.repository.WeakAreaItem
import com.example.domain.ExamCountdown
import com.example.domain.importer.SourceStudyGenerator
import com.example.domain.importer.SourceTextExtractor
import com.example.domain.model.BleptComponent
import com.example.domain.model.SyllabusDomain
import com.example.media.VideoPlaybackManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ComponentProgress(
    val component: BleptComponent,
    val progressPercent: Int,
    val topicsReviewed: Int = 0,
    val totalTopics: Int = 0,
    val questionsMastered: Int = 0,
    val totalQuestions: Int = 0,
    val gwaContribution: Double = 0.0
)

data class ContinueActivity(
    val isPractice: Boolean,
    val targetId: String,
    val attemptId: Long,
    val title: String,
    val subtitle: String
)

data class HomeUiState(
    val greeting: String = "Good day",
    val daysUntilExam: Int = ExamCountdown.daysUntilExam(),
    val continueActivity: ContinueActivity? = null,
    val componentProgress: List<ComponentProgress> = emptyList(),
    val weakAreas: List<WeakAreaItem> = emptyList(),
    val coverageStats: CoverageStatsUiState = CoverageStatsUiState(),
    val gurongPinoyLink: LinkedAppEntity? = null,
    val gurongPinoyHasOfflineCopy: Boolean = false,
    val flashcardStats: FlashcardLifetimeStats = FlashcardLifetimeStats(),
    val streakPetState: StreakPetState = StreakPetState()
)

data class DomainReadiness(
    val domain: SyllabusDomain,
    val topicsReviewed: Int,
    val totalTopics: Int,
    val questionsAttempted: Int,
    val questionsMastered: Int,
    val totalQuestions: Int,
    val readinessPercent: Int
)

data class CoverageStatsUiState(
    val overallReadinessPercent: Int = 0,
    val topicsReviewedCount: Int = 0,
    val totalTopicsCount: Int = 0,
    val questionsMasteredCount: Int = 0,
    val totalQuestionsCount: Int = 0,
    val savedItemsCount: Int = 0,
    val componentProgress: List<ComponentProgress> = emptyList(),
    val domainReadinessList: List<DomainReadiness> = emptyList(),
    val recentAttempts: List<ExamAttemptSummary> = emptyList()
)

class HomeViewModel(
    private val repository: SaliganRepository,
    private val flashcardStatsStore: FlashcardStatsStore = FlashcardStatsStore(),
    private val streakPetStore: StreakPetStore = StreakPetStore()
) : ViewModel() {

    init {
        streakPetStore.refreshForToday()
        viewModelScope.launch {
            repository.ensureGurongPinoyLinkedApp()
        }
    }

    val coverageStatsUiState: StateFlow<CoverageStatsUiState> = combine(
        repository.observeTopicProgressMap(),
        repository.observeQuestionStatsMap(),
        repository.observeBookmarkedSourceIds(),
        repository.observeExamAttempts(),
        repository.observeCustomContentRevision()
    ) { topicProgress, questionStats, sourceBookmarks, attempts, _ ->
        val domainStats = repository.allBleptDomains.map { domain ->
            val activeTopics = domain.topics.filter { !it.isSupplementary && !it.isComingSoon }
            val reviewedCount = activeTopics.count { topicProgress[it.id]?.isReviewed == true }
            val domainQuestions = repository.allQuestions.filter {
                SaliganContentCatalog.resolveDomainId(it.domainId, it.topicId) == domain.id &&
                    !SaliganContentCatalog.isSupplementaryTopic(it.topicId)
            }
            val attemptedCount = domainQuestions.count { (questionStats[it.id]?.attempts ?: 0) > 0 }
            val masteredCount = domainQuestions.count { questionStats[it.id]?.lastAnsweredCorrect == true }

            val topicScore = if (activeTopics.isEmpty()) 0.0 else reviewedCount.toDouble() / activeTopics.size
            val questionScore = if (domainQuestions.isEmpty()) 0.0 else masteredCount.toDouble() / domainQuestions.size
            val combined = when {
                activeTopics.isNotEmpty() && domainQuestions.isNotEmpty() ->
                    ((topicScore * 0.45 + questionScore * 0.55) * 100).toInt()
                activeTopics.isNotEmpty() -> (topicScore * 100).toInt()
                domainQuestions.isNotEmpty() -> (questionScore * 100).toInt()
                else -> 0
            }.coerceIn(0, 100)

            DomainReadiness(
                domain = domain,
                topicsReviewed = reviewedCount,
                totalTopics = activeTopics.size,
                questionsAttempted = attemptedCount,
                questionsMastered = masteredCount,
                totalQuestions = domainQuestions.size,
                readinessPercent = combined
            )
        }

        val compProgress = listOf(
            BleptComponent.GENERAL_EDUCATION,
            BleptComponent.PROFESSIONAL_EDUCATION,
            BleptComponent.SOCIAL_STUDIES
        ).map { comp ->
            val analytics = repository.computeComponentAnalytics(comp, topicProgress, questionStats)
            ComponentProgress(
                component = comp,
                progressPercent = analytics.progressPercent,
                topicsReviewed = analytics.topicsReviewed,
                totalTopics = analytics.totalTopics,
                questionsMastered = analytics.questionsMastered,
                totalQuestions = analytics.totalQuestions,
                gwaContribution = analytics.gwaContribution
            )
        }

        val weightedReadiness = compProgress.sumOf {
            (it.progressPercent * it.component.examSharePercent) / 100.0
        }.toInt().coerceIn(0, 100)

        val activeAllTopics = repository.allTopics.filter { !it.isSupplementary && !it.isComingSoon }
        val totalTopics = activeAllTopics.size
        val reviewedTopics = activeAllTopics.count { topicProgress[it.id]?.isReviewed == true }
        val activeAllQuestions = repository.allQuestions.filterNot {
            SaliganContentCatalog.isSupplementaryTopic(it.topicId)
        }
        val totalQuestions = activeAllQuestions.size
        val masteredQuestions = activeAllQuestions.count { questionStats[it.id]?.lastAnsweredCorrect == true }
        val savedCount = topicProgress.values.count { it.isBookmarked } +
            questionStats.values.count { it.isBookmarked } +
            sourceBookmarks.size

        CoverageStatsUiState(
            overallReadinessPercent = weightedReadiness,
            topicsReviewedCount = reviewedTopics,
            totalTopicsCount = totalTopics,
            questionsMasteredCount = masteredQuestions,
            totalQuestionsCount = totalQuestions,
            savedItemsCount = savedCount,
            componentProgress = compProgress,
            domainReadinessList = domainStats,
            recentAttempts = attempts.take(6)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CoverageStatsUiState(
            totalTopicsCount = repository.allTopics.size,
            totalQuestionsCount = repository.allQuestions.size,
            componentProgress = listOf(
                BleptComponent.GENERAL_EDUCATION,
                BleptComponent.PROFESSIONAL_EDUCATION,
                BleptComponent.SOCIAL_STUDIES
            ).map { comp -> ComponentProgress(component = comp, progressPercent = 0) }
        )
    )

    val homeUiState: StateFlow<HomeUiState> = combine(
        combine(
            repository.observeTopicProgressMap(),
            repository.observeQuestionStatsMap(),
            repository.observeSettings(),
            coverageStatsUiState,
            repository.observeLinkedApps()
        ) { topicProgress, questionStats, settings, coverageStats, linkedApps ->
            val components = coverageStats.componentProgress.ifEmpty {
                listOf(
                    BleptComponent.GENERAL_EDUCATION,
                    BleptComponent.PROFESSIONAL_EDUCATION,
                    BleptComponent.SOCIAL_STUDIES
                ).map { comp ->
                    val analytics = repository.computeComponentAnalytics(comp, topicProgress, questionStats)
                    ComponentProgress(
                        component = comp,
                        progressPercent = analytics.progressPercent,
                        topicsReviewed = analytics.topicsReviewed,
                        totalTopics = analytics.totalTopics,
                        questionsMastered = analytics.questionsMastered,
                        totalQuestions = analytics.totalQuestions,
                        gwaContribution = analytics.gwaContribution
                    )
                }
            }

            val weakAreas = repository.computeWeakAreas(topicProgress, questionStats, limit = 3)

            val defaultTopic = SaliganContentCatalog.domains.firstOrNull()?.topics?.firstOrNull()
            val continueItem = when (settings.lastActivityType) {
                "PRACTICE" -> ContinueActivity(
                    isPractice = true,
                    targetId = settings.lastActivityId,
                    attemptId = settings.lastAttemptId,
                    title = settings.lastActivityTitle.ifBlank { "Last Practice Session" },
                    subtitle = settings.lastActivitySubtitle.ifBlank { "Review your recent assessment" }
                )
                "LESSON" -> ContinueActivity(
                    isPractice = false,
                    targetId = settings.lastActivityId,
                    attemptId = 0L,
                    title = settings.lastActivityTitle.ifBlank { defaultTopic?.title ?: "Start Lesson" },
                    subtitle = settings.lastActivitySubtitle.ifBlank { "Study Notes" }
                )
                else -> defaultTopic?.let { t ->
                    ContinueActivity(
                        isPractice = false,
                        targetId = t.id,
                        attemptId = 0L,
                        title = "${t.code} ${t.title}",
                        subtitle = "Recommended starting lesson"
                    )
                }
            }

            val gurongPinoyLink = linkedApps.firstOrNull { repository.isGurongPinoyLink(it) }
            val gurongPinoyHasOfflineCopy = gurongPinoyLink?.let { repository.hasOfflineArchive(it) } == true

            HomeUiState(
                greeting = ExamCountdown.timeOfDayGreeting(),
                daysUntilExam = ExamCountdown.daysUntilExam(),
                continueActivity = continueItem,
                componentProgress = components,
                weakAreas = weakAreas,
                coverageStats = coverageStats,
                gurongPinoyLink = gurongPinoyLink,
                gurongPinoyHasOfflineCopy = gurongPinoyHasOfflineCopy
            )
        },
        flashcardStatsStore.stats,
        streakPetStore.state
    ) { homeState, flashcardStats, streakPetState ->
        homeState.copy(
            flashcardStats = flashcardStats,
            streakPetState = streakPetState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(
            flashcardStats = flashcardStatsStore.stats.value,
            streakPetState = streakPetStore.state.value
        )
    )

    fun refreshStreakForToday() {
        streakPetStore.refreshForToday()
    }

    fun claimStreakMilestone(day: Int): String? = streakPetStore.claimMilestoneReward(day)

    fun feedStreakPet(): Result<String> = streakPetStore.feedPet()

    fun petStreakCompanion(): String = streakPetStore.petCompanion()

    fun buyOrEquipPetAccessory(accessoryId: String): Result<String> =
        streakPetStore.buyOrEquipAccessory(accessoryId)

    suspend fun ensureGurongPinoyLink(): LinkedAppEntity = repository.ensureGurongPinoyLinkedApp()

    fun saveGurongPinoyLink(
        title: String,
        url: String,
        openIn: LinkOpenTarget,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val target = repository.ensureGurongPinoyLinkedApp()
            val result = repository.updateLinkedApp(
                linkId = target.id,
                title = title,
                url = url,
                openIn = openIn
            )
            onResult(result)
        }
    }
}

class SaliganViewModelFactory(
    private val repository: SaliganRepository,
    private val sourceTextExtractor: SourceTextExtractor? = null,
    private val sourceStudyGenerator: SourceStudyGenerator? = null,
    private val videoLibraryStore: VideoLibraryStore? = null,
    private val videoPlaybackManager: VideoPlaybackManager? = null,
    private val sourceFolderStore: SourceFolderStore? = null,
    private val flashcardStatsStore: FlashcardStatsStore? = null,
    private val streakPetStore: StreakPetStore? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(
                repository = repository,
                flashcardStatsStore = flashcardStatsStore ?: FlashcardStatsStore(),
                streakPetStore = streakPetStore ?: repository.streakPetStore ?: StreakPetStore()
            ) as T
            modelClass.isAssignableFrom(SyllabusViewModel::class.java) -> SyllabusViewModel(repository) as T
            modelClass.isAssignableFrom(TopicDetailViewModel::class.java) -> TopicDetailViewModel(repository) as T
            modelClass.isAssignableFrom(AssessmentViewModel::class.java) -> AssessmentViewModel(repository) as T
            modelClass.isAssignableFrom(SourcesViewModel::class.java) -> SourcesViewModel(
                repository = repository,
                sourceTextExtractor = sourceTextExtractor ?: SourceTextExtractor(),
                sourceStudyGenerator = sourceStudyGenerator ?: SourceStudyGenerator(),
                sourceFolderStore = sourceFolderStore ?: repository.sourceFolderStore ?: SourceFolderStore()
            ) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(repository) as T
            modelClass.isAssignableFrom(CustomContentViewModel::class.java) -> CustomContentViewModel(repository) as T
            modelClass.isAssignableFrom(BankAuditViewModel::class.java) -> BankAuditViewModel(repository) as T
            modelClass.isAssignableFrom(ItemAnalysisViewModel::class.java) -> ItemAnalysisViewModel(repository) as T
            modelClass.isAssignableFrom(MistakeLogViewModel::class.java) -> MistakeLogViewModel(repository) as T
            modelClass.isAssignableFrom(FlashcardsViewModel::class.java) -> FlashcardsViewModel(
                repository = repository,
                statsStore = flashcardStatsStore ?: FlashcardStatsStore(),
                streakPetStore = streakPetStore ?: repository.streakPetStore
            ) as T
            modelClass.isAssignableFrom(VideosViewModel::class.java) -> {
                val store = requireNotNull(videoLibraryStore) { "VideoLibraryStore is required for VideosViewModel" }
                val manager = requireNotNull(videoPlaybackManager) { "VideoPlaybackManager is required for VideosViewModel" }
                VideosViewModel(store, manager) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
