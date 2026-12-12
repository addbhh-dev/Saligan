package com.example.domain.analysis

import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedQuestionEntity
import com.example.data.repository.ExamAttemptSummary
import com.example.domain.model.AssessmentMode
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import java.util.concurrent.TimeUnit

enum class AnalysisModeFilter(val label: String) {
    ALL_MODES("All modes"),
    MOCK_ONLY("Mock exams only")
}

enum class AnalysisTimeFilter(val label: String, val days: Long?) {
    LAST_7_DAYS("Last 7 days", 7L),
    LAST_30_DAYS("Last 30 days", 30L),
    ALL_TIME("All time", null)
}

enum class ItemAnalysisFlag(val label: String, val shortDescription: String) {
    TOO_EASY(
        label = "Too easy",
        shortDescription = "Over 90% correct"
    ),
    TOO_HARD(
        label = "Too hard",
        shortDescription = "Under 30% correct"
    ),
    STRONG_DISTRACTOR(
        label = "Strong distractor",
        shortDescription = "Wrong choice picked more than the key answer"
    ),
    UNUSED_DISTRACTOR(
        label = "Unused distractor",
        shortDescription = "Choice never picked after 5+ attempts"
    )
}

data class AnalyzedQuestionItem(
    val question: Question,
    val timesSeen: Int,
    val correctCount: Int,
    val accuracyPercent: Int,
    val choicePickCounts: List<Int>,
    val flags: List<ItemAnalysisFlag>,
    val isImported: Boolean,
    val importedEntity: ImportedQuestionEntity? = null,
    val isBookmarked: Boolean = false,
    val component: BleptComponent,
    val subjectTitle: String,
    val topicTitle: String
)

data class TopicAccuracyRow(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val answeredCount: Int,
    val correctCount: Int,
    val accuracyPercent: Int,
    val component: BleptComponent? = null
)

data class CognitiveAccuracyRow(
    val level: CognitiveLevel,
    val answeredCount: Int,
    val correctCount: Int,
    val accuracyPercent: Int
)

data class CompetencyAccuracyRow(
    val code: String,
    val answeredCount: Int,
    val correctCount: Int,
    val accuracyPercent: Int
)

data class MockExamTrendPoint(
    val attemptId: Long,
    val title: String,
    val scorePercent: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val completedAt: Long
)

data class ComponentRatingCheck(
    val component: BleptComponent,
    val answeredCount: Int,
    val correctCount: Int,
    val accuracyPercent: Int,
    val hasData: Boolean,
    val isBelow50Floor: Boolean
)

data class BleptRatingCheck(
    val componentStatuses: List<ComponentRatingCheck> = emptyList(),
    val weightedGeneralAveragePercent: Int? = null,
    val allComponentsAttempted: Boolean = false,
    val anyBelow50Floor: Boolean = false,
    val meets75GeneralAverage: Boolean = false,
    val passesOfficialCriteria: Boolean = false
)

data class ItemAnalysisReport(
    val modeFilter: AnalysisModeFilter = AnalysisModeFilter.ALL_MODES,
    val timeFilter: AnalysisTimeFilter = AnalysisTimeFilter.ALL_TIME,
    val totalAttemptsConsidered: Int = 0,
    val totalItemsAnsweredCount: Int = 0,
    val totalQuestionsAnalyzed: Int = 0,
    val overallAccuracyPercent: Int = 0,
    val analyzedItems: List<AnalyzedQuestionItem> = emptyList(),
    val componentAccuracies: List<TopicAccuracyRow> = emptyList(),
    val domainAccuracies: List<TopicAccuracyRow> = emptyList(),
    val subjectAccuracies: List<TopicAccuracyRow> = emptyList(),
    val topicAccuracies: List<TopicAccuracyRow> = emptyList(),
    val cognitiveAccuracies: List<CognitiveAccuracyRow> = emptyList(),
    val competencyAccuracies: List<CompetencyAccuracyRow> = emptyList(),
    val ratingCheck: BleptRatingCheck = BleptRatingCheck(),
    val mockExamTrend: List<MockExamTrendPoint> = emptyList(),
    val averageMockScorePercent: Int? = null,
    val highestMockScorePercent: Int? = null
) {
    val isEmpty: Boolean get() = analyzedItems.isEmpty()
}

object ItemAnalysisAnalyzer {

    fun analyze(
        attempts: List<ExamAttemptSummary>,
        allQuestions: List<Question>,
        importedQuestions: List<ImportedQuestionEntity>,
        bookmarkedQuestionIds: Set<String>,
        modeFilter: AnalysisModeFilter = AnalysisModeFilter.ALL_MODES,
        timeFilter: AnalysisTimeFilter = AnalysisTimeFilter.ALL_TIME,
        nowTimestamp: Long = System.currentTimeMillis()
    ): ItemAnalysisReport {
        // 1. Filter attempts by mode and time
        val filteredAttempts = attempts.filter { attempt ->
            val matchesMode = when (modeFilter) {
                AnalysisModeFilter.ALL_MODES -> true
                AnalysisModeFilter.MOCK_ONLY -> attempt.mode == AssessmentMode.MOCK_EXAM
            }
            val matchesTime = if (timeFilter.days != null) {
                val cutoff = nowTimestamp - TimeUnit.DAYS.toMillis(timeFilter.days)
                attempt.completedAt >= cutoff
            } else {
                true
            }
            matchesMode && matchesTime
        }

        if (filteredAttempts.isEmpty()) {
            return ItemAnalysisReport(
                modeFilter = modeFilter,
                timeFilter = timeFilter,
                totalAttemptsConsidered = 0
            )
        }

        val questionMap = allQuestions.associateBy { it.id }
        val importedMap = importedQuestions.associateBy { it.id }

        // Accumulate statistics per questionId
        class QuestionAcc(
            var timesSeen: Int = 0,
            var correctCount: Int = 0,
            val choicePicks: MutableList<Int> = mutableListOf()
        )

        val questionStats = mutableMapOf<String, QuestionAcc>()
        var totalAnsweredCount = 0
        var totalCorrectCount = 0

        for (attempt in filteredAttempts) {
            for (detail in attempt.answerDetails) {
                val q = questionMap[detail.questionId] ?: continue
                val acc = questionStats.getOrPut(q.id) {
                    QuestionAcc(
                        choicePicks = MutableList(q.choices.size) { 0 }
                    )
                }

                // If choice size changed or mismatched, ensure capacity
                while (acc.choicePicks.size < q.choices.size) {
                    acc.choicePicks.add(0)
                }

                acc.timesSeen += 1
                totalAnsweredCount += 1

                val selected = detail.selectedIndex
                if (selected != null && selected in 0 until acc.choicePicks.size) {
                    acc.choicePicks[selected] = acc.choicePicks[selected] + 1
                }

                if (detail.isCorrect) {
                    acc.correctCount += 1
                    totalCorrectCount += 1
                }
            }
        }

        // Build AnalyzedQuestionItem list
        val analyzedList = mutableListOf<AnalyzedQuestionItem>()

        for ((qId, acc) in questionStats) {
            val q = questionMap[qId] ?: continue
            val timesSeen = acc.timesSeen
            if (timesSeen <= 0) continue

            val accuracyPercent = (acc.correctCount * 100) / timesSeen
            val flags = mutableListOf<ItemAnalysisFlag>()

            // Flags apply only after seen 3+ times
            if (timesSeen >= 3) {
                if (acc.correctCount * 10 > timesSeen * 9) {
                    flags.add(ItemAnalysisFlag.TOO_EASY)
                }
                if (acc.correctCount * 10 < timesSeen * 3) {
                    flags.add(ItemAnalysisFlag.TOO_HARD)
                }

                val correctPicks = acc.choicePicks.getOrElse(q.correctIndex) { 0 }
                // Strong distractor check: a wrong choice picked more often than the correct one
                var hasStrongDistractor = false
                for (idx in 0 until q.choices.size) {
                    if (idx != q.correctIndex) {
                        val wrongPicks = acc.choicePicks.getOrElse(idx) { 0 }
                        if (wrongPicks > correctPicks) {
                            hasStrongDistractor = true
                            break
                        }
                    }
                }
                if (hasStrongDistractor) {
                    flags.add(ItemAnalysisFlag.STRONG_DISTRACTOR)
                }

                // Unused distractor check: a choice never picked after 5+ attempts
                if (timesSeen >= 5) {
                    var hasUnusedDistractor = false
                    for (idx in 0 until q.choices.size) {
                        if (idx != q.correctIndex) {
                            val wrongPicks = acc.choicePicks.getOrElse(idx) { 0 }
                            if (wrongPicks == 0) {
                                hasUnusedDistractor = true
                                break
                            }
                        }
                    }
                    if (hasUnusedDistractor) {
                        flags.add(ItemAnalysisFlag.UNUSED_DISTRACTOR)
                    }
                }
            }

            val resolvedDomainId = SaliganContentCatalog.resolveDomainId(q.domainId, q.topicId)
            val domain = SaliganContentCatalog.findDomain(resolvedDomainId)
            val component = domain?.component ?: BleptComponent.SOCIAL_STUDIES
            val topicObj = SaliganContentCatalog.findTopic(q.topicId)
            val subjectTitle = domain?.let { "${it.code}: ${it.shortTitle}" }
                ?: topicObj?.title
                ?: component.shortTitle
            val topicTitle = topicObj?.title
                ?: domain?.shortTitle
                ?: "Topic"

            analyzedList.add(
                AnalyzedQuestionItem(
                    question = q,
                    timesSeen = timesSeen,
                    correctCount = acc.correctCount,
                    accuracyPercent = accuracyPercent,
                    choicePickCounts = acc.choicePicks.toList(),
                    flags = flags,
                    isImported = importedMap.containsKey(q.id),
                    importedEntity = importedMap[q.id],
                    isBookmarked = q.id in bookmarkedQuestionIds,
                    component = component,
                    subjectTitle = subjectTitle,
                    topicTitle = topicTitle
                )
            )
        }

        // Sort items by lowest accuracy first by default (weakest items first)
        analyzedList.sortWith(compareBy<AnalyzedQuestionItem> { it.accuracyPercent }.thenByDescending { it.timesSeen })

        // 2. Topic level breakdown: TOS component, domain, and topic (sorted weakest first)
        val componentStats = mutableMapOf<BleptComponent, Pair<Int, Int>>() // component -> (answered, correct)
        val domainStats = mutableMapOf<String, Triple<String, BleptComponent, Pair<Int, Int>>>() // domainId -> (title, comp, (answered, correct))
        val topicStats = mutableMapOf<String, Triple<String, BleptComponent, Pair<Int, Int>>>() // topicId -> (title, comp, (answered, correct))
        val cognitiveStats = mutableMapOf<CognitiveLevel, Pair<Int, Int>>()
        val competencyStats = mutableMapOf<String, Pair<Int, Int>>()

        for (item in analyzedList) {
            val q = item.question
            val comp = item.component
            val answered = item.timesSeen
            val correct = item.correctCount
            val resolvedDomainId = SaliganContentCatalog.resolveDomainId(q.domainId, q.topicId)

            // Component
            val currentComp = componentStats.getOrDefault(comp, 0 to 0)
            componentStats[comp] = (currentComp.first + answered) to (currentComp.second + correct)

            // Domain
            val currentDomain = domainStats.getOrDefault(resolvedDomainId, Triple(item.subjectTitle, comp, 0 to 0))
            domainStats[resolvedDomainId] = Triple(
                item.subjectTitle,
                comp,
                (currentDomain.third.first + answered) to (currentDomain.third.second + correct)
            )

            // Topic
            val topicKey = q.topicId.ifBlank { resolvedDomainId }
            val currentTopic = topicStats.getOrDefault(topicKey, Triple(item.topicTitle, comp, 0 to 0))
            topicStats[topicKey] = Triple(
                item.topicTitle,
                comp,
                (currentTopic.third.first + answered) to (currentTopic.third.second + correct)
            )

            // Cognitive (only where tagged)
            if (q.cognitiveLevel != CognitiveLevel.UNTAGGED) {
                val currentCog = cognitiveStats.getOrDefault(q.cognitiveLevel, 0 to 0)
                cognitiveStats[q.cognitiveLevel] = (currentCog.first + answered) to (currentCog.second + correct)
            }

            // Competency (only where tagged)
            if (q.competencyCode.isNotBlank()) {
                val currentCompCode = competencyStats.getOrDefault(q.competencyCode, 0 to 0)
                competencyStats[q.competencyCode] = (currentCompCode.first + answered) to (currentCompCode.second + correct)
            }
        }

        val componentRows = componentStats.map { (comp, counts) ->
            val pct = if (counts.first == 0) 0 else (counts.second * 100) / counts.first
            TopicAccuracyRow(
                id = comp.name,
                title = comp.title,
                subtitle = "${counts.second}/${counts.first} correct • ${comp.examSharePercent}% BLEPT share",
                answeredCount = counts.first,
                correctCount = counts.second,
                accuracyPercent = pct,
                component = comp
            )
        }.sortedWith(compareBy<TopicAccuracyRow> { it.accuracyPercent }.thenByDescending { it.answeredCount })

        val domainRows = domainStats.map { (domainId, data) ->
            val (title, comp, counts) = data
            val pct = if (counts.first == 0) 0 else (counts.second * 100) / counts.first
            val domainObj = SaliganContentCatalog.findDomain(domainId)
            val weightText = domainObj?.let { "${it.tosWeightPercent}% of ${comp.shortTitle}" } ?: comp.title
            TopicAccuracyRow(
                id = domainId,
                title = title,
                subtitle = "$weightText • ${counts.second}/${counts.first} correct",
                answeredCount = counts.first,
                correctCount = counts.second,
                accuracyPercent = pct,
                component = comp
            )
        }.sortedWith(compareBy<TopicAccuracyRow> { it.accuracyPercent }.thenByDescending { it.answeredCount })

        val topicRows = topicStats.map { (key, data) ->
            val (title, comp, counts) = data
            val pct = if (counts.first == 0) 0 else (counts.second * 100) / counts.first
            TopicAccuracyRow(
                id = key,
                title = title,
                subtitle = "${comp.shortTitle} • ${counts.second}/${counts.first} correct",
                answeredCount = counts.first,
                correctCount = counts.second,
                accuracyPercent = pct,
                component = comp
            )
        }.sortedWith(compareBy<TopicAccuracyRow> { it.accuracyPercent }.thenByDescending { it.answeredCount })

        val cognitiveRows = cognitiveStats.map { (lvl, counts) ->
            val pct = if (counts.first == 0) 0 else (counts.second * 100) / counts.first
            CognitiveAccuracyRow(
                level = lvl,
                answeredCount = counts.first,
                correctCount = counts.second,
                accuracyPercent = pct
            )
        }.sortedWith(compareBy<CognitiveAccuracyRow> { it.accuracyPercent }.thenByDescending { it.answeredCount })

        val competencyRows = competencyStats.map { (code, counts) ->
            val pct = if (counts.first == 0) 0 else (counts.second * 100) / counts.first
            CompetencyAccuracyRow(
                code = code,
                answeredCount = counts.first,
                correctCount = counts.second,
                accuracyPercent = pct
            )
        }.sortedWith(compareBy<CompetencyAccuracyRow> { it.accuracyPercent }.thenByDescending { it.answeredCount })

        // BLEPT 50% component floor & 75% weighted general average check (GE 20%, PE 40%, SS 40%)
        val componentStatuses = BleptComponent.entries.map { comp ->
            val (answered, correct) = componentStats[comp] ?: (0 to 0)
            val pct = if (answered == 0) 0 else (correct * 100) / answered
            ComponentRatingCheck(
                component = comp,
                answeredCount = answered,
                correctCount = correct,
                accuracyPercent = pct,
                hasData = answered > 0,
                isBelow50Floor = answered > 0 && pct < 50
            )
        }
        val activeComponents = componentStatuses.filter { it.hasData }
        val activeWeightSum = activeComponents.sumOf { it.component.examSharePercent }
        val weightedAvg = if (activeComponents.isEmpty() || activeWeightSum == 0) {
            null
        } else {
            val weightedSum = activeComponents.sumOf { status ->
                (status.correctCount * 100.0 / status.answeredCount) * status.component.examSharePercent
            }
            kotlin.math.round(weightedSum / activeWeightSum).toInt().coerceIn(0, 100)
        }
        val allAttempted = componentStatuses.all { it.hasData }
        val anyBelow50 = componentStatuses.any { it.isBelow50Floor }
        val meets75 = (weightedAvg ?: 0) >= 75
        val ratingCheck = BleptRatingCheck(
            componentStatuses = componentStatuses,
            weightedGeneralAveragePercent = weightedAvg,
            allComponentsAttempted = allAttempted,
            anyBelow50Floor = anyBelow50,
            meets75GeneralAverage = weightedAvg != null && meets75,
            passesOfficialCriteria = weightedAvg != null && allAttempted && !anyBelow50 && meets75
        )

        // 3. Mock Exam Trend
        val mockExamAttempts = filteredAttempts
            .filter { it.mode == AssessmentMode.MOCK_EXAM }
            .sortedBy { it.completedAt }

        val mockTrend = mockExamAttempts.map { a ->
            MockExamTrendPoint(
                attemptId = a.id,
                title = a.title,
                scorePercent = a.scorePercent,
                correctCount = a.correctCount,
                totalQuestions = a.totalQuestions,
                passed = a.passed,
                completedAt = a.completedAt
            )
        }

        val avgMock = if (mockTrend.isNotEmpty()) {
            mockTrend.map { it.scorePercent }.average().toInt()
        } else null

        val highestMock = mockTrend.maxOfOrNull { it.scorePercent }

        val overallAccuracy = if (totalAnsweredCount == 0) 0 else (totalCorrectCount * 100) / totalAnsweredCount

        return ItemAnalysisReport(
            modeFilter = modeFilter,
            timeFilter = timeFilter,
            totalAttemptsConsidered = filteredAttempts.size,
            totalItemsAnsweredCount = totalAnsweredCount,
            totalQuestionsAnalyzed = analyzedList.size,
            overallAccuracyPercent = overallAccuracy,
            analyzedItems = analyzedList,
            componentAccuracies = componentRows,
            domainAccuracies = domainRows,
            subjectAccuracies = domainRows,
            topicAccuracies = topicRows,
            cognitiveAccuracies = cognitiveRows,
            competencyAccuracies = competencyRows,
            ratingCheck = ratingCheck,
            mockExamTrend = mockTrend,
            averageMockScorePercent = avgMock,
            highestMockScorePercent = highestMock
        )
    }
}
