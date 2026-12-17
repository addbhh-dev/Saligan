package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.FlashcardLifetimeStats
import com.example.data.local.FlashcardStatsStore
import com.example.data.local.StreakPetStore
import com.example.data.repository.SaliganRepository
import com.example.domain.flashcards.ConfidenceRating
import com.example.domain.flashcards.FlashcardSrsState
import com.example.domain.flashcards.Sm2Scheduler
import com.example.domain.model.BleptComponent
import com.example.domain.model.ReviewStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TwoOptionChoice(
    val text: String,
    val isCorrect: Boolean
)

data class TwoOptionQuiz(
    val choices: List<TwoOptionChoice>
)

data class StudyFlashcard(
    val id: String,
    val component: BleptComponent,
    val topicCode: String,
    val topicTitle: String,
    val cardType: String,
    val front: String,
    val back: String,
    val hint: String,
    val twoOptionQuiz: TwoOptionQuiz? = null
)

data class FlashcardsUiState(
    val selectedComponent: BleptComponent? = null,
    val sprintSize: Int = 10,
    val totalAvailableCount: Int = 0,
    val dueCount: Int = 0,
    val queue: List<StudyFlashcard> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val hintRevealed: Boolean = false,
    val selectedChoiceIndex: Int? = null,
    val sprintTargetCount: Int = 0,
    val masteredCardIds: Set<String> = emptySet(),
    val retriedCardIds: Set<String> = emptySet(),
    val missedCards: List<StudyFlashcard> = emptyList(),
    val sessionXp: Int = 0,
    val currentStreak: Int = 0,
    val bestSessionStreak: Int = 0,
    val lastRewardBanner: String? = null,
    val sprintComplete: Boolean = false,
    val lifetimeStats: FlashcardLifetimeStats = FlashcardLifetimeStats(),
    val srsMap: Map<String, FlashcardSrsState> = emptyMap()
) {
    val currentCard: StudyFlashcard?
        get() = if (!sprintComplete && currentIndex in queue.indices) queue[currentIndex] else null

    val currentCardSrs: FlashcardSrsState?
        get() = currentCard?.let { srsMap[it.id] }

    val intervalPreviews: Map<ConfidenceRating, String>
        get() {
            val card = currentCard ?: return ConfidenceRating.entries.associateWith {
                Sm2Scheduler.formatInterval(0)
            }
            return Sm2Scheduler.previewIntervals(srsMap[card.id], card.id)
        }

    val comboMultiplier: Double
        get() = comboMultiplierForStreak(currentStreak)

    val nextGotItXp: Int
        get() = calculateRatingXp(
            rating = ConfidenceRating.GOOD,
            streakBeforeAnswer = currentStreak,
            usedHint = hintRevealed
        )

    fun nextXpFor(rating: ConfidenceRating): Int = calculateRatingXp(
        rating = rating,
        streakBeforeAnswer = currentStreak,
        usedHint = hintRevealed
    )

    val firstTryAccuracyPercent: Int
        get() {
            if (masteredCardIds.isEmpty()) return 100
            val firstTryCount = masteredCardIds.count { it !in retriedCardIds }
            return ((firstTryCount * 100) / masteredCardIds.size).coerceIn(0, 100)
        }

    companion object {
        const val STILL_LEARNING_XP = 5
        const val TWO_OPTION_BONUS_XP = 3
        const val SPRINT_BONUS_XP = 25

        fun comboMultiplierForStreak(streak: Int): Double = when {
            streak >= 7 -> 3.0
            streak >= 4 -> 2.0
            streak >= 2 -> 1.5
            else -> 1.0
        }

        fun calculateRatingXp(
            rating: ConfidenceRating,
            streakBeforeAnswer: Int,
            usedHint: Boolean
        ): Int {
            if (rating == ConfidenceRating.AGAIN) return STILL_LEARNING_XP
            val nextStreak = streakBeforeAnswer + 1
            val mult = comboMultiplierForStreak(nextStreak)
            val base = when (rating) {
                ConfidenceRating.HARD -> if (usedHint) 7 else 9
                ConfidenceRating.GOOD -> if (usedHint) 8 else 12
                ConfidenceRating.EASY -> if (usedHint) 12 else 16
                ConfidenceRating.AGAIN -> STILL_LEARNING_XP
            }
            return (base * mult).toInt()
        }

        fun calculateGotItXp(streakBeforeAnswer: Int, usedHint: Boolean): Int =
            calculateRatingXp(ConfidenceRating.GOOD, streakBeforeAnswer, usedHint)
    }
}

class FlashcardsViewModel(
    private val repository: SaliganRepository,
    private val statsStore: FlashcardStatsStore,
    private val streakPetStore: StreakPetStore? = null
) : ViewModel() {

    private var allDeckCards: List<StudyFlashcard> = buildDeckCards()
    private val _uiState = MutableStateFlow(
        FlashcardsUiState(
            lifetimeStats = statsStore.stats.value,
            srsMap = statsStore.srsMap.value
        )
    )
    val uiState: StateFlow<FlashcardsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            statsStore.stats.collect { lifetime ->
                _uiState.update { it.copy(lifetimeStats = lifetime) }
            }
        }
        viewModelScope.launch {
            statsStore.srsMap.collect { srs ->
                _uiState.update { state ->
                    val pool = filteredPool(state.selectedComponent)
                    val now = System.currentTimeMillis()
                    state.copy(
                        srsMap = srs,
                        dueCount = countDueCards(pool, srs, now)
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.observeCustomContentRevision().collect {
                allDeckCards = buildDeckCards()
                val activeState = _uiState.value
                if (activeState.queue.isEmpty()) {
                    startSprint(
                        component = activeState.selectedComponent,
                        sprintSize = activeState.sprintSize
                    )
                } else {
                    val filtered = filteredPool(activeState.selectedComponent)
                    val now = System.currentTimeMillis()
                    _uiState.update {
                        it.copy(
                            totalAvailableCount = filtered.size,
                            dueCount = countDueCards(filtered, it.srsMap, now)
                        )
                    }
                }
            }
        }
        startSprint(component = null, sprintSize = 10)
    }

    fun selectComponent(component: BleptComponent?) {
        startSprint(component = component, sprintSize = _uiState.value.sprintSize)
    }

    fun setSprintSize(size: Int) {
        val normalized = size.coerceAtLeast(5)
        startSprint(component = _uiState.value.selectedComponent, sprintSize = normalized)
    }

    fun shuffleDeck() {
        startSprint(
            component = _uiState.value.selectedComponent,
            sprintSize = _uiState.value.sprintSize
        )
    }

    fun startNewSprint(onlyMissed: Boolean = false) {
        val current = _uiState.value
        if (onlyMissed && current.missedCards.isNotEmpty()) {
            val missedQueue = current.missedCards.shuffled().map(::reshuffleChoices)
            _uiState.update {
                it.copy(
                    queue = missedQueue,
                    currentIndex = 0,
                    isFlipped = false,
                    hintRevealed = false,
                    selectedChoiceIndex = null,
                    sprintTargetCount = missedQueue.size,
                    masteredCardIds = emptySet(),
                    retriedCardIds = emptySet(),
                    missedCards = emptyList(),
                    sessionXp = 0,
                    currentStreak = 0,
                    bestSessionStreak = 0,
                    lastRewardBanner = null,
                    sprintComplete = false
                )
            }
            return
        }
        startSprint(component = current.selectedComponent, sprintSize = current.sprintSize)
    }

    fun flipCard() {
        if (_uiState.value.sprintComplete || _uiState.value.currentCard == null) return
        _uiState.update { it.copy(isFlipped = !it.isFlipped) }
    }

    fun revealHint() {
        if (_uiState.value.sprintComplete || _uiState.value.currentCard == null) return
        _uiState.update { it.copy(hintRevealed = true) }
    }

    fun selectTwoOptionChoice(choiceIndex: Int) {
        val state = _uiState.value
        if (state.sprintComplete) return
        val card = state.currentCard ?: return
        val quiz = card.twoOptionQuiz ?: return
        if (choiceIndex !in quiz.choices.indices) return
        if (state.selectedChoiceIndex != null) {
            // Already selected once for this card turn; still ensure card flips open.
            if (!state.isFlipped) {
                _uiState.update { it.copy(isFlipped = true) }
            }
            return
        }

        val picked = quiz.choices[choiceIndex]
        val bonusXp = if (picked.isCorrect) FlashcardsUiState.TWO_OPTION_BONUS_XP else 0
        if (bonusXp > 0) {
            statsStore.recordCardProgress(
                xpEarned = bonusXp,
                streak = state.bestSessionStreak,
                masteredDelta = 0
            )
        }

        _uiState.update {
            it.copy(
                selectedChoiceIndex = choiceIndex,
                isFlipped = true,
                sessionXp = state.sessionXp + bonusXp,
                lastRewardBanner = if (picked.isCorrect) {
                    "+$bonusXp XP • Right choice! Rate confidence below"
                } else {
                    "Wrong choice • Review answer & rate confidence"
                }
            )
        }
    }

    fun markGotIt() {
        rateCard(ConfidenceRating.GOOD)
    }

    fun markStillLearning() {
        rateCard(ConfidenceRating.AGAIN)
    }

    fun rateCard(rating: ConfidenceRating, nowMillis: Long = System.currentTimeMillis()) {
        val state = _uiState.value
        val card = state.currentCard ?: return
        val updatedSrs = statsStore.recordSrsReview(card.id, rating, nowMillis)
        val intervalLabel = Sm2Scheduler.formatInterval(updatedSrs.intervalDays)

        if (rating == ConfidenceRating.AGAIN) {
            val earnedXp = FlashcardsUiState.STILL_LEARNING_XP
            val mutableQueue = state.queue.toMutableList()
            val insertIndex = (state.currentIndex + 3).coerceAtMost(mutableQueue.size)
            mutableQueue.add(insertIndex, reshuffleChoices(card))

            val updatedMissed = if (state.missedCards.any { it.id == card.id }) {
                state.missedCards
            } else {
                state.missedCards + card
            }

            statsStore.recordCardProgress(
                xpEarned = earnedXp,
                streak = state.bestSessionStreak,
                masteredDelta = 0
            )
            streakPetStore?.recordFlashcardReviewed(1)

            _uiState.update {
                it.copy(
                    queue = mutableQueue,
                    currentIndex = state.currentIndex + 1,
                    isFlipped = false,
                    hintRevealed = false,
                    selectedChoiceIndex = null,
                    retriedCardIds = state.retriedCardIds + card.id,
                    missedCards = updatedMissed,
                    sessionXp = state.sessionXp + earnedXp,
                    currentStreak = 0,
                    lastRewardBanner = "+$earnedXp XP • Again ($intervalLabel) • Re-queued"
                )
            }
            return
        }

        val newStreak = state.currentStreak + 1
        val earnedXp = FlashcardsUiState.calculateRatingXp(
            rating = rating,
            streakBeforeAnswer = state.currentStreak,
            usedHint = state.hintRevealed
        )
        val newMastered = state.masteredCardIds + card.id
        val isSprintDone = newMastered.size >= state.sprintTargetCount || state.currentIndex >= state.queue.lastIndex
        val completionBonus = if (isSprintDone) FlashcardsUiState.SPRINT_BONUS_XP else 0
        val mult = FlashcardsUiState.comboMultiplierForStreak(newStreak)
        val banner = buildString {
            append("+$earnedXp XP • ${rating.label} ($intervalLabel)")
            if (mult > 1.0) {
                val multLabel = if (mult % 1.0 == 0.0) "${mult.toInt()}x" else "${mult}x"
                append(" • $multLabel!")
            }
        }

        statsStore.recordCardProgress(
            xpEarned = earnedXp,
            streak = maxOf(state.bestSessionStreak, newStreak),
            masteredDelta = if (card.id in state.masteredCardIds) 0 else 1
        )
        streakPetStore?.recordFlashcardReviewed(1)
        if (isSprintDone) {
            statsStore.recordSprintCompleted(completionBonus)
        }

        _uiState.update {
            it.copy(
                currentIndex = if (isSprintDone) state.currentIndex else state.currentIndex + 1,
                isFlipped = false,
                hintRevealed = false,
                selectedChoiceIndex = null,
                masteredCardIds = newMastered,
                sessionXp = state.sessionXp + earnedXp + completionBonus,
                currentStreak = newStreak,
                bestSessionStreak = maxOf(state.bestSessionStreak, newStreak),
                lastRewardBanner = if (isSprintDone) "+${earnedXp + completionBonus} XP • Sprint Bonus!" else banner,
                sprintComplete = isSprintDone
            )
        }
    }

    private fun startSprint(component: BleptComponent?, sprintSize: Int) {
        val pool = filteredPool(component)
        val srs = statsStore.srsMap.value
        val now = System.currentTimeMillis()
        val picked = orderBySpacedRepetition(pool, srs, now)
            .take(sprintSize.coerceAtLeast(1))
            .map(::reshuffleChoices)

        _uiState.update {
            it.copy(
                selectedComponent = component,
                sprintSize = sprintSize,
                totalAvailableCount = pool.size,
                dueCount = countDueCards(pool, srs, now),
                queue = picked,
                currentIndex = 0,
                isFlipped = false,
                hintRevealed = false,
                selectedChoiceIndex = null,
                sprintTargetCount = picked.size,
                masteredCardIds = emptySet(),
                retriedCardIds = emptySet(),
                missedCards = emptyList(),
                sessionXp = 0,
                currentStreak = 0,
                bestSessionStreak = 0,
                lastRewardBanner = null,
                sprintComplete = false,
                srsMap = srs
            )
        }
    }

    private fun orderBySpacedRepetition(
        pool: List<StudyFlashcard>,
        srs: Map<String, FlashcardSrsState>,
        nowMillis: Long
    ): List<StudyFlashcard> {
        val due = pool.filter { srs[it.id]?.isDue(nowMillis) == true }
            .sortedBy { srs[it.id]?.dueAtMillis ?: 0L }
        val unseen = pool.filter { srs[it.id] == null }.shuffled()
        val upcoming = pool.filter {
            val state = srs[it.id]
            state != null && !state.isDue(nowMillis)
        }.sortedBy { srs[it.id]?.dueAtMillis ?: Long.MAX_VALUE }
        return due + unseen + upcoming
    }

    private fun countDueCards(
        pool: List<StudyFlashcard>,
        srs: Map<String, FlashcardSrsState>,
        nowMillis: Long
    ): Int = pool.count { srs[it.id]?.isDue(nowMillis) == true }

    private fun reshuffleChoices(card: StudyFlashcard): StudyFlashcard {
        val quiz = card.twoOptionQuiz ?: return card
        return card.copy(twoOptionQuiz = quiz.copy(choices = quiz.choices.shuffled()))
    }

    private fun filteredPool(component: BleptComponent?): List<StudyFlashcard> {
        return if (component == null) {
            allDeckCards
        } else {
            allDeckCards.filter { it.component == component }
        }
    }

    private fun buildDeckCards(): List<StudyFlashcard> {
        val cards = mutableListOf<StudyFlashcard>()
        val seenFronts = HashSet<String>()

        repository.allTopics
            .filter { !it.isSupplementary && !it.isComingSoon }
            .forEach { topic ->
                val domain = SaliganContentCatalog.findDomain(topic.domainId)
                val component = domain?.component ?: BleptComponent.GENERAL_EDUCATION

                topic.richContent?.flashcards.orEmpty().forEachIndexed { idx, fc ->
                    val frontClean = fc.front.trim()
                    val backClean = fc.back.trim()
                    if (frontClean.isNotEmpty() && backClean.isNotEmpty() && seenFronts.add(frontClean.lowercase())) {
                        cards += StudyFlashcard(
                            id = "fc_${topic.id}_$idx",
                            component = component,
                            topicCode = topic.code,
                            topicTitle = topic.title,
                            cardType = fc.type.ifBlank { "Concept" },
                            front = frontClean,
                            back = backClean,
                            hint = "${topic.title} (${fc.type.ifBlank { "Concept" }})"
                        )
                    }
                }

                topic.keyTerms.forEachIndexed { idx, kt ->
                    val termClean = kt.term.trim()
                    val defClean = kt.definition.trim()
                    if (termClean.isNotEmpty() && defClean.isNotEmpty() && seenFronts.add(termClean.lowercase())) {
                        cards += StudyFlashcard(
                            id = "kt_${topic.id}_$idx",
                            component = component,
                            topicCode = topic.code,
                            topicTitle = topic.title,
                            cardType = "Key Term",
                            front = termClean,
                            back = defClean,
                            hint = "${component.shortTitle} • ${topic.title}"
                        )
                    }
                }
            }

        // Attach 2-option choices to every second concise Concept / Key Term card using a peer answer in the same component
        val cardsByComponent = cards.groupBy { it.component }
        val enrichedLessonCards = cards.mapIndexed { idx, card ->
            if (idx % 2 == 0 && card.back.length <= 160) {
                val peers = cardsByComponent[card.component].orEmpty()
                    .filter { it.id != card.id && !it.back.equals(card.back, ignoreCase = true) && it.back.length <= 160 }
                val distractor = peers.getOrNull(idx % peers.size.coerceAtLeast(1))
                if (distractor != null) {
                    card.copy(
                        twoOptionQuiz = TwoOptionQuiz(
                            choices = listOf(
                                TwoOptionChoice(text = card.back, isCorrect = true),
                                TwoOptionChoice(text = distractor.back, isCorrect = false)
                            )
                        )
                    )
                } else {
                    card
                }
            } else {
                card
            }
        }.toMutableList()

        repository.allQuestions
            .filter { q ->
                q.reviewStatus == ReviewStatus.APPROVED &&
                    !SaliganContentCatalog.isSupplementaryTopic(q.topicId) &&
                    q.correctIndex in q.choices.indices
            }
            .forEachIndexed { qIdx, q ->
                val frontClean = q.stem.trim()
                if (frontClean.isNotEmpty() && seenFronts.add(frontClean.lowercase())) {
                    val resolvedDomainId = SaliganContentCatalog.resolveDomainId(q.domainId, q.topicId)
                    val domain = SaliganContentCatalog.findDomain(resolvedDomainId)
                    val topic = SaliganContentCatalog.findTopic(q.topicId)
                    val component = domain?.component ?: BleptComponent.GENERAL_EDUCATION
                    val answer = q.choices[q.correctIndex].trim()
                    val distractor = q.choices.withIndex()
                        .firstOrNull { (i, text) -> i != q.correctIndex && text.isNotBlank() && !text.equals(answer, ignoreCase = true) }
                        ?.value
                        ?.trim()
                    val twoOptionQuiz = if (distractor != null && qIdx % 3 != 2) {
                        TwoOptionQuiz(
                            choices = listOf(
                                TwoOptionChoice(text = answer, isCorrect = true),
                                TwoOptionChoice(text = distractor, isCorrect = false)
                            )
                        )
                    } else {
                        null
                    }
                    val backText = buildString {
                        append(answer)
                        val rationale = q.rationale.trim()
                        if (rationale.isNotEmpty()) {
                            append("\n\n")
                            append(rationale)
                        }
                    }
                    val hintText = q.referenceHint.trim().ifBlank {
                        topic?.title ?: domain?.shortTitle ?: component.shortTitle
                    }
                    enrichedLessonCards += StudyFlashcard(
                        id = "q_${q.id}",
                        component = component,
                        topicCode = topic?.code ?: domain?.code ?: component.shortTitle,
                        topicTitle = topic?.title ?: domain?.shortTitle ?: component.title,
                        cardType = "Active Recall",
                        front = frontClean,
                        back = backText,
                        hint = hintText,
                        twoOptionQuiz = twoOptionQuiz
                    )
                }
            }

        return enrichedLessonCards
    }
}
