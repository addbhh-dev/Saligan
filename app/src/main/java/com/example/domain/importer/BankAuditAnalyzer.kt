package com.example.domain.importer

import com.example.data.content.SaliganContentCatalog
import com.example.data.local.ImportedQuestionEntity
import com.example.domain.model.BleptComponent
import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty
import com.example.domain.model.ReviewStatus
import com.example.domain.model.SyllabusDomain
import kotlin.math.roundToInt

data class AuditQuestionItem(
    val id: String,
    val isImported: Boolean,
    val importedEntity: ImportedQuestionEntity?,
    val builtInQuestion: Question?,
    val component: BleptComponent,
    val domainId: String,
    val domainTitle: String,
    val topicId: String,
    val topicTitle: String,
    val stem: String,
    val choices: List<String>,
    val correctIndex: Int,
    val rationale: String,
    val difficulty: QuestionDifficulty,
    val referenceHint: String,
    val competencyCode: String,
    val cognitiveLevel: CognitiveLevel,
    val reviewStatus: ReviewStatus,
    val parsed: ParsedImportedQuestion,
    val warnings: List<ImportSkippedItem> = emptyList()
)

data class QualityWarningEntry(
    val warning: ImportSkippedItem,
    val item: AuditQuestionItem?
)

data class QualityWarningGroup(
    val category: QualityWarningCategory,
    val entries: List<QualityWarningEntry>
) {
    val count: Int get() = entries.size
}

data class CognitiveBreakdownRow(
    val level: CognitiveLevel,
    val count: Int,
    val percent: Double
)

data class ComponentTosCoverageRow(
    val component: BleptComponent,
    val itemCount: Int,
    val approvedCount: Int,
    val actualPercent: Double,
    val targetTosPercent: Double
) {
    val deltaPercent: Double get() = actualPercent - targetTosPercent
}

data class TosTopicCoverageRow(
    val topicId: String,
    val code: String,
    val title: String,
    val component: BleptComponent,
    val domainId: String,
    val domainTitle: String,
    val itemCount: Int,
    val approvedCount: Int,
    val pendingOrRejectedCount: Int,
    val actualPercent: Double,
    val targetTosPercent: Double,
    val recommendedItemCount: Int
) {
    val deltaPercent: Double get() = actualPercent - targetTosPercent
}

data class BankAuditReport(
    val totalQuestions: Int = 0,
    val builtInCount: Int = 0,
    val importedCount: Int = 0,
    val approvedCount: Int = 0,
    val pendingCount: Int = 0,
    val rejectedCount: Int = 0,
    val flaggedItemsCount: Int = 0,
    val totalWarningsCount: Int = 0,
    val warningGroups: List<QualityWarningGroup> = emptyList(),
    val flaggedItems: List<AuditQuestionItem> = emptyList(),
    val allItems: List<AuditQuestionItem> = emptyList(),
    val cognitiveBreakdown: List<CognitiveBreakdownRow> = emptyList(),
    val applyOrHigherCount: Int = 0,
    val applyOrHigherPercent: Double = 0.0,
    val meetsApplyTarget: Boolean = false,
    val keyDistribution: Map<Int, Int> = emptyMap(),
    val longestChoiceIsKeyCount: Int = 0,
    val longestChoiceIsKeyPercent: Double = 0.0,
    val componentCoverage: List<ComponentTosCoverageRow> = emptyList(),
    val topicCoverage: List<TosTopicCoverageRow> = emptyList()
)

object BankAuditAnalyzer {

    fun analyze(
        builtInQuestions: List<Question> = SaliganContentCatalog.builtInQuestions,
        importedQuestions: List<ImportedQuestionEntity>,
        bleptDomains: List<SyllabusDomain> = SaliganContentCatalog.builtInAllBleptDomains,
        allDomainsWithCustom: List<SyllabusDomain> = SaliganContentCatalog.allBleptDomains
    ): BankAuditReport {
        val domainLookup = allDomainsWithCustom.associateBy { it.id }
        val topicLookup = allDomainsWithCustom.flatMap { it.topics }.associateBy { it.id }
        val importedById = importedQuestions.associateBy { it.id }

        val combinedItems = mutableListOf<AuditQuestionItem>()

        builtInQuestions
            .filter { it.id !in importedById }
            .forEach { q ->
                val resolvedDomainId = SaliganContentCatalog.resolveDomainId(q.domainId, q.topicId)
                val domain = domainLookup[resolvedDomainId]
                val topic = topicLookup[q.topicId]
                val component = domain?.component ?: inferComponent(resolvedDomainId, "")
                val parsed = ParsedImportedQuestion(
                    id = q.id,
                    domainId = resolvedDomainId,
                    topicId = q.topicId,
                    componentName = component.title,
                    subjectName = domain?.shortTitle ?: component.shortTitle,
                    tosTopic = topic?.title ?: q.referenceHint,
                    stem = q.stem,
                    choices = q.choices,
                    correctIndex = q.correctIndex,
                    rationale = q.rationale,
                    difficulty = q.difficulty,
                    referenceHint = q.referenceHint,
                    competencyCode = q.competencyCode,
                    cognitiveLevel = q.cognitiveLevel,
                    reviewStatus = q.reviewStatus
                )
                combinedItems += AuditQuestionItem(
                    id = q.id,
                    isImported = false,
                    importedEntity = null,
                    builtInQuestion = q,
                    component = component,
                    domainId = resolvedDomainId,
                    domainTitle = domain?.shortTitle ?: component.shortTitle,
                    topicId = q.topicId,
                    topicTitle = topic?.title ?: domain?.shortTitle ?: q.topicId,
                    stem = q.stem,
                    choices = q.choices,
                    correctIndex = q.correctIndex,
                    rationale = q.rationale,
                    difficulty = q.difficulty,
                    referenceHint = q.referenceHint,
                    competencyCode = q.competencyCode,
                    cognitiveLevel = q.cognitiveLevel,
                    reviewStatus = q.reviewStatus,
                    parsed = parsed
                )
            }

        importedQuestions.forEach { entity ->
            val parsedChoices = SaliganContentImporter.deserializeStringList(entity.choicesJson)
            val parsed = CustomContentCodec.toParsedQuestion(entity, parsedChoices)
            val resolvedDomainId = SaliganContentCatalog.resolveDomainId(entity.domainId, entity.topicId)
            val domain = domainLookup[resolvedDomainId]
            val topic = topicLookup[entity.topicId]
            val component = domain?.component ?: inferComponent(resolvedDomainId, entity.componentName)
            combinedItems += AuditQuestionItem(
                id = entity.id,
                isImported = true,
                importedEntity = entity,
                builtInQuestion = null,
                component = component,
                domainId = resolvedDomainId,
                domainTitle = domain?.shortTitle ?: entity.subjectName.ifBlank { component.shortTitle },
                topicId = entity.topicId,
                topicTitle = topic?.title ?: entity.tosTopic.ifBlank { domain?.shortTitle ?: entity.topicId },
                stem = entity.stem,
                choices = parsed.choices,
                correctIndex = parsed.correctIndex,
                rationale = parsed.rationale,
                difficulty = parsed.difficulty,
                referenceHint = parsed.referenceHint,
                competencyCode = parsed.competencyCode,
                cognitiveLevel = parsed.cognitiveLevel,
                reviewStatus = parsed.reviewStatus,
                parsed = parsed
            )
        }

        val rawWarnings = ItemQualityChecker.check(
            lessons = emptyList(),
            questions = combinedItems.map { it.parsed }
        )

        val warningsByItemId = rawWarnings.groupBy { it.label }
        val itemsWithWarnings = combinedItems.map { item ->
            item.copy(warnings = warningsByItemId[item.id].orEmpty())
        }
        val itemById = itemsWithWarnings.associateBy { it.id }

        val warningGroups = rawWarnings
            .groupBy { ItemQualityChecker.categorizeWarning(it) }
            .entries
            .sortedByDescending { it.value.size }
            .map { (category, list) ->
                QualityWarningGroup(
                    category = category,
                    entries = list.map { warning ->
                        QualityWarningEntry(
                            warning = warning,
                            item = itemById[warning.label]
                        )
                    }
                )
            }

        val total = itemsWithWarnings.size
        val cognitiveCounts = itemsWithWarnings.groupingBy { it.cognitiveLevel }.eachCount()
        val cognitiveBreakdown = CognitiveLevel.entries.map { level ->
            val count = cognitiveCounts[level] ?: 0
            val pct = if (total == 0) 0.0 else (count * 100.0) / total
            CognitiveBreakdownRow(
                level = level,
                count = count,
                percent = pct
            )
        }

        val applyOrHigherCount = itemsWithWarnings.count { it.cognitiveLevel.isApplyOrHigher }
        val applyOrHigherPercent = if (total == 0) 0.0 else (applyOrHigherCount * 100.0) / total
        val meetsApplyTarget = total > 0 && applyOrHigherCount * 2 >= total

        val componentCoverage = BleptComponent.entries.map { comp ->
            val compItems = itemsWithWarnings.filter { it.component == comp }
            val actualPct = if (total == 0) 0.0 else (compItems.size * 100.0) / total
            ComponentTosCoverageRow(
                component = comp,
                itemCount = compItems.size,
                approvedCount = compItems.count { it.reviewStatus == ReviewStatus.APPROVED },
                actualPercent = actualPct,
                targetTosPercent = comp.examSharePercent.toDouble()
            )
        }

        val topicCoverage = computeTopicCoverage(
            items = itemsWithWarnings,
            builtInDomains = bleptDomains,
            allDomains = allDomainsWithCustom
        )

        val keyDistribution = (0..3).associateWith { idx ->
            itemsWithWarnings.count { it.correctIndex == idx }
        }
        val longestChoiceIsKeyCount = itemsWithWarnings.count { item ->
            if (item.choices.size < 2 || item.correctIndex !in item.choices.indices) {
                false
            } else {
                val keyLen = item.choices[item.correctIndex].trim().length
                val maxOther = item.choices
                    .filterIndexed { idx, _ -> idx != item.correctIndex }
                    .maxOf { it.trim().length }
                keyLen > maxOther
            }
        }
        val longestChoiceIsKeyPercent = if (total == 0) 0.0 else (longestChoiceIsKeyCount * 100.0) / total

        val flaggedItems = itemsWithWarnings
            .filter { it.warnings.isNotEmpty() }
            .sortedByDescending { it.warnings.size }

        return BankAuditReport(
            totalQuestions = total,
            builtInCount = itemsWithWarnings.count { !it.isImported },
            importedCount = itemsWithWarnings.count { it.isImported },
            approvedCount = itemsWithWarnings.count { it.reviewStatus == ReviewStatus.APPROVED },
            pendingCount = itemsWithWarnings.count { it.reviewStatus == ReviewStatus.PENDING },
            rejectedCount = itemsWithWarnings.count { it.reviewStatus == ReviewStatus.REJECTED },
            flaggedItemsCount = flaggedItems.size,
            totalWarningsCount = rawWarnings.size,
            warningGroups = warningGroups,
            flaggedItems = flaggedItems,
            allItems = itemsWithWarnings,
            cognitiveBreakdown = cognitiveBreakdown,
            applyOrHigherCount = applyOrHigherCount,
            applyOrHigherPercent = applyOrHigherPercent,
            meetsApplyTarget = meetsApplyTarget,
            keyDistribution = keyDistribution,
            longestChoiceIsKeyCount = longestChoiceIsKeyCount,
            longestChoiceIsKeyPercent = longestChoiceIsKeyPercent,
            componentCoverage = componentCoverage,
            topicCoverage = topicCoverage
        )
    }

    private fun computeTopicCoverage(
        items: List<AuditQuestionItem>,
        builtInDomains: List<SyllabusDomain>,
        allDomains: List<SyllabusDomain>
    ): List<TosTopicCoverageRow> {
        val total = items.size
        val rows = mutableListOf<TosTopicCoverageRow>()
        val coveredTopicIds = mutableSetOf<String>()

        // Calculate official BLEPT TOS target % per built-in domain & TOS topic (sums to 100.0%)
        val targetWeightByTopicId = mutableMapOf<String, Double>()
        val targetWeightByEmptyDomainId = mutableMapOf<String, Double>()
        builtInDomains.forEach { d ->
            val domainExamShare = (d.component.examSharePercent * d.tosWeightPercent) / 100.0
            val tosTopics = d.topics.filter { !it.isSupplementary }
            if (tosTopics.isNotEmpty()) {
                val perTopic = domainExamShare / tosTopics.size
                tosTopics.forEach { targetWeightByTopicId[it.id] = perTopic }
            } else {
                targetWeightByEmptyDomainId[d.id] = domainExamShare
            }
            d.topics.filter { it.isSupplementary }.forEach {
                targetWeightByTopicId[it.id] = 0.0
            }
        }

        val itemsByTopicId = items.groupBy { it.topicId }
        allDomains.forEach { domain ->
            if (domain.topics.isEmpty()) {
                coveredTopicIds += domain.id
                val domainItems = items.filter { it.topicId == domain.id || (it.domainId == domain.id && it.topicId !in coveredTopicIds) }
                val approved = domainItems.count { it.reviewStatus == ReviewStatus.APPROVED }
                val targetPct = targetWeightByEmptyDomainId[domain.id] ?: 0.0
                val actualPct = if (total == 0) 0.0 else (domainItems.size * 100.0) / total
                val recommended = if (total == 0 || targetPct <= 0.0) 0 else ((targetPct / 100.0) * total).roundToInt()
                rows += TosTopicCoverageRow(
                    topicId = domain.id,
                    code = domain.code,
                    title = "${domain.shortTitle} (No topics yet)",
                    component = domain.component,
                    domainId = domain.id,
                    domainTitle = domain.shortTitle,
                    itemCount = domainItems.size,
                    approvedCount = approved,
                    pendingOrRejectedCount = domainItems.size - approved,
                    actualPercent = actualPct,
                    targetTosPercent = targetPct,
                    recommendedItemCount = recommended
                )
            } else {
                domain.topics.forEach { topic ->
                    coveredTopicIds += topic.id
                    val topicItems = itemsByTopicId[topic.id].orEmpty()
                    val approved = topicItems.count { it.reviewStatus == ReviewStatus.APPROVED }
                    val targetPct = targetWeightByTopicId[topic.id] ?: 0.0
                    val actualPct = if (total == 0) 0.0 else (topicItems.size * 100.0) / total
                    val recommended = if (total == 0 || targetPct <= 0.0) 0 else ((targetPct / 100.0) * total).roundToInt()

                    rows += TosTopicCoverageRow(
                        topicId = topic.id,
                        code = topic.code,
                        title = topic.title,
                        component = domain.component,
                        domainId = domain.id,
                        domainTitle = domain.shortTitle,
                        itemCount = topicItems.size,
                        approvedCount = approved,
                        pendingOrRejectedCount = topicItems.size - approved,
                        actualPercent = actualPct,
                        targetTosPercent = targetPct,
                        recommendedItemCount = recommended
                    )
                }
            }
        }

        // Include any custom/imported questions mapped to topicIds not present in domains
        items.filter { it.topicId !in coveredTopicIds }
            .groupBy { it.topicId }
            .forEach { (topicId, topicItems) ->
                val sample = topicItems.first()
                val approved = topicItems.count { it.reviewStatus == ReviewStatus.APPROVED }
                val actualPct = if (total == 0) 0.0 else (topicItems.size * 100.0) / total
                rows += TosTopicCoverageRow(
                    topicId = topicId,
                    code = "CUSTOM",
                    title = sample.topicTitle.ifBlank { topicId },
                    component = sample.component,
                    domainId = sample.domainId,
                    domainTitle = sample.domainTitle,
                    itemCount = topicItems.size,
                    approvedCount = approved,
                    pendingOrRejectedCount = topicItems.size - approved,
                    actualPercent = actualPct,
                    targetTosPercent = 0.0,
                    recommendedItemCount = 0
                )
            }

        return rows
    }

    private fun inferComponent(domainId: String, componentName: String): BleptComponent {
        SaliganContentCatalog.findDomain(domainId)?.let { return it.component }
        val lower = componentName.lowercase()
        val domainLower = domainId.lowercase()
        return when {
            domainLower.startsWith("dom_ge") || "gen" in lower -> BleptComponent.GENERAL_EDUCATION
            domainLower.startsWith("dom_pe") || "prof" in lower -> BleptComponent.PROFESSIONAL_EDUCATION
            else -> BleptComponent.SOCIAL_STUDIES
        }
    }
}
