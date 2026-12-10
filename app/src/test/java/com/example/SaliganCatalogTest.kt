package com.example

import com.example.data.content.SaliganContentCatalog
import com.example.domain.ExamCountdown
import com.example.domain.model.BleptComponent
import com.example.notifications.InactivityReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class SaliganCatalogTest {

    @Test
    fun tosWeightsSumTo100() {
        val totalWeight = SaliganContentCatalog.domains.sumOf { it.tosWeightPercent }
        assertEquals(100, totalWeight)
    }

    @Test
    fun generalEducationHas10SubjectsWith15QuestionsEach() {
        val genEdAreas = SaliganContentCatalog.subjectAreasForComponent(BleptComponent.GENERAL_EDUCATION)
        assertEquals(10, genEdAreas.size)
        genEdAreas.forEach { area ->
            val questions = SaliganContentCatalog.questionsForSubjectArea(area)
            assertEquals("Expected 15 items for ${area.title}", 15, questions.size)
        }
        assertEquals(150, SaliganContentCatalog.questionsForDomain("dom_gen_ed").size)
    }

    @Test
    fun professionalEducationHas6AreasWith60Questions() {
        val profEdAreas = SaliganContentCatalog.subjectAreasForComponent(BleptComponent.PROFESSIONAL_EDUCATION)
        assertEquals(6, profEdAreas.size)
        profEdAreas.forEach { area ->
            val questions = SaliganContentCatalog.questionsForSubjectArea(area)
            assertEquals("Expected 10 items for ${area.title}", 10, questions.size)
        }
        assertEquals(60, SaliganContentCatalog.questionsForDomain("dom_prof_ed").size)
    }

    @Test
    fun selectedAreaIdsFilterAcrossComponentsAccurately() {
        val singleGenEd = SaliganContentCatalog.questionsForSelectedAreaIds(setOf("top_ge_comm_lit"))
        assertEquals(15, singleGenEd.size)
        assertTrue(singleGenEd.all { it.topicId == "top_ge_comm_lit" })

        val crossComponent = SaliganContentCatalog.questionsForSelectedAreaIds(
            setOf("top_ge_comm_lit", "top_pe_learning", "dom_geography")
        )
        val expected = 15 + 10 + SaliganContentCatalog.questionsForDomain("dom_geography").size
        assertEquals(expected, crossComponent.size)
    }

    @Test
    fun questionBankHasAtLeast300UniqueValidQuestions() {
        val questions = SaliganContentCatalog.allQuestions
        assertTrue("Expected at least 300 questions", questions.size >= 300)
        assertEquals(questions.size, questions.map { it.id }.toSet().size)

        val validDomainIds = SaliganContentCatalog.allBleptDomains.map { it.id }.toSet()
        val validTopicIds = SaliganContentCatalog.allTopics.map { it.id }.toSet()

        questions.forEach { q ->
            assertTrue("Valid domain for ${q.id}", q.domainId in validDomainIds)
            assertTrue("Valid topic for ${q.id}", q.topicId in validTopicIds)
            assertEquals("4 choices for ${q.id}", 4, q.choices.size)
            assertTrue("Valid correctIndex for ${q.id}", q.correctIndex in 0..3)
            assertTrue("Non-blank rationale for ${q.id}", q.rationale.isNotBlank())
        }
    }

    @Test
    fun curatedSourcesReferenceValidDomains() {
        val validDomainIds = SaliganContentCatalog.allBleptDomains.map { it.id }.toSet()
        assertTrue(SaliganContentCatalog.allSources.size >= 15)
        SaliganContentCatalog.allSources.forEach { src ->
            assertTrue("Valid domain for ${src.id}", src.domainId in validDomainIds)
            assertTrue("Focus points present for ${src.id}", src.letFocusPoints.isNotEmpty())
        }
    }

    @Test
    fun examCountdownCalculatesDaysToMarch212027() {
        val dec9 = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 9, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        assertEquals(102, ExamCountdown.daysUntilExam(dec9))
    }

    @Test
    fun reminderMessageMentionsCountdownAndWeakArea() {
        val (title, body) = InactivityReminderScheduler.buildFriendlyMessage(
            daysAway = 5,
            daysUntilExam = 102,
            weakAreaTitle = "Geography",
            seed = 0L
        )
        assertTrue(title.contains("102") || body.contains("102"))
        assertTrue(body.contains("Geography"))
    }
}
