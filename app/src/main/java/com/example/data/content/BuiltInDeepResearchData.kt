package com.example.data.content

import com.example.domain.model.KeyTerm
import com.example.domain.model.RichLessonContent
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusTopic

data class DeepTopicSupplement(
    val topicId: String,
    val estimatedMinutes: Int,
    val enrichedSummary: String? = null,
    val extraTerms: List<KeyTerm> = emptyList(),
    val extraBoardTips: List<String> = emptyList(),
    val richContent: RichLessonContent
)

object BuiltInDeepResearchData {

    private val allSupplements: Map<String, DeepTopicSupplement> by lazy {
        (DeepResearchGenEdData.supplements +
            DeepResearchProfEdData.supplements +
            DeepResearchSocStudData.supplements)
            .associateBy { it.topicId }
    }

    fun hasDeepResearch(topicId: String): Boolean = allSupplements.containsKey(topicId)

    fun findSupplement(topicId: String): DeepTopicSupplement? = allSupplements[topicId]

    fun trendsAndIssuesTopic(): SyllabusTopic {
        val domain = SaliganContentCatalog.findDomain("dom_ss_a")
        val sup = findSupplement("dom_ss_a")
        return SyllabusTopic(
            id = "dom_ss_a",
            domainId = "dom_ss_a",
            code = domain?.code ?: "A",
            title = "Trends & Contemporary Global-Philippine Issues",
            summary = sup?.enrichedSummary
                ?: "Analytic synthesis of WPS maritime law, BARMM transition, climate justice, ASEAN, AI literacy, and demographic transition.",
            estimatedMinutes = sup?.estimatedMinutes ?: 20,
            studyNotes = StudyNoteContent(
                overview = sup?.enrichedSummary ?: domain?.description.orEmpty(),
                sections = emptyList()
            ),
            keyTerms = sup?.extraTerms.orEmpty(),
            boardTips = sup?.extraBoardTips.orEmpty(),
            richContent = sup?.richContent,
            isSupplementary = false,
            isComingSoon = false
        )
    }

    fun enrichTopic(topic: SyllabusTopic): SyllabusTopic {
        val sup = findSupplement(topic.id) ?: return topic
        val mergedTerms = (topic.keyTerms + sup.extraTerms)
            .distinctBy { it.term.trim().lowercase() }
        val mergedTips = (topic.boardTips + sup.extraBoardTips)
            .filter { it.isNotBlank() }
            .distinctBy { it.trim().lowercase() }
        val mergedRich = mergeRichContent(base = sup.richContent, override = topic.richContent, topicId = topic.id)
        return topic.copy(
            summary = if (topic.isComingSoon && !sup.enrichedSummary.isNullOrBlank()) {
                sup.enrichedSummary
            } else {
                topic.summary
            },
            estimatedMinutes = maxOf(topic.estimatedMinutes, sup.estimatedMinutes),
            keyTerms = mergedTerms,
            boardTips = mergedTips,
            richContent = mergedRich,
            isComingSoon = false
        )
    }

    fun mergeRichContent(
        base: RichLessonContent?,
        override: RichLessonContent?,
        topicId: String
    ): RichLessonContent? {
        if (base == null) return override
        if (override == null) return base
        val mergedSections = buildList {
            val byType = override.sections.groupBy { it.type }
            val baseByType = base.sections.groupBy { it.type }
            com.example.domain.model.RichSectionType.entries.forEach { stage ->
                val customStage = byType[stage].orEmpty()
                val baseStage = baseByType[stage].orEmpty()
                if (customStage.isNotEmpty()) {
                    addAll(customStage)
                    // Append complementary deep sections if user added partial custom notes
                    baseStage.filter { b ->
                        customStage.none { c -> c.heading.equals(b.heading, ignoreCase = true) }
                    }.let { extra ->
                        if (customStage.size == 1 && customStage.first().paragraphs.sumOf { it.length } < 180) {
                            addAll(extra)
                        }
                    }
                } else {
                    addAll(baseStage)
                }
            }
        }
        return RichLessonContent(
            topicId = override.topicId.ifBlank { topicId },
            objectives = (override.objectives + base.objectives).distinct().take(6),
            hook = override.hook.ifBlank { base.hook },
            sections = mergedSections,
            myths = (override.myths + base.myths).distinctBy { it.statement.trim().lowercase() },
            traps = (override.traps + base.traps).distinctBy { it.scenario.trim().lowercase() },
            keyPoints = (override.keyPoints + base.keyPoints).distinctBy { it.trim().lowercase() },
            upgradesTopicId = override.upgradesTopicId.ifBlank { base.upgradesTopicId },
            learningOutcome = override.learningOutcome.ifBlank { base.learningOutcome },
            part = override.part.ifBlank { base.part },
            commonlyConfused = (override.commonlyConfused + base.commonlyConfused)
                .distinctBy { it.confusion.trim().lowercase() },
            highYieldTips = (override.highYieldTips + base.highYieldTips)
                .distinctBy { it.text.trim().lowercase() },
            flashcards = (override.flashcards + base.flashcards)
                .distinctBy { it.front.trim().lowercase() },
            mnemonic = override.mnemonic.ifBlank { base.mnemonic },
            unitKeyFacts = override.unitKeyFacts ?: base.unitKeyFacts,
            sources = (override.sources + base.sources)
                .distinctBy { it.claim.trim().lowercase() },
            verifyFlags = (override.verifyFlags + base.verifyFlags).distinct()
        )
    }
}
