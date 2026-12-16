package com.example

import com.example.data.content.SaliganContentCatalog
import com.example.domain.ExamCountdown
import com.example.domain.model.BleptComponent
import com.example.notifications.InactivityReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class SaliganCatalogTest {

    @Test
    fun tosWeightsSumTo100And150MockItemsPerComponent() {
        BleptComponent.entries.forEach { component ->
            val compDomains = SaliganContentCatalog.domainsForComponent(component)
            assertEquals(
                "Weights in ${component.title} must sum to 100%",
                100,
                compDomains.sumOf { it.tosWeightPercent }
            )
            assertEquals(
                "Mock items in ${component.title} must sum to 150",
                150,
                compDomains.sumOf { it.mockItemCount }
            )
        }
        assertEquals(16, SaliganContentCatalog.allBleptDomains.size)
        assertEquals(100, BleptComponent.entries.sumOf { it.examSharePercent })
    }

    @Test
    fun generalEducationHasOfficial3WeightedDomainsAndRizalArtSplit() {
        val geDomains = SaliganContentCatalog.domainsForComponent(BleptComponent.GENERAL_EDUCATION)
        assertEquals(listOf("GE-A", "GE-B", "GE-C"), geDomains.map { it.code })
        assertEquals(listOf(40, 30, 30), geDomains.map { it.tosWeightPercent })
        assertEquals(listOf(60, 45, 45), geDomains.map { it.mockItemCount })

        val rizal = SaliganContentCatalog.findTopic("top_ge_art_rizal")!!
        val artApp = SaliganContentCatalog.findTopic("top_ge_art_appreciation")!!
        assertEquals("The Life and Works of Rizal", rizal.title)
        assertEquals("dom_ge_b", rizal.domainId)
        assertEquals("dom_ge_c", artApp.domainId)
        assertEquals(7, SaliganContentCatalog.questionsForTopic("top_ge_art_rizal").size)
        assertEquals(8, SaliganContentCatalog.questionsForTopic("top_ge_art_appreciation").size)

        val litTopic = SaliganContentCatalog.findTopic("top_ge_lit")!!
        assertTrue(litTopic.isSupplementary)
        assertEquals(15, SaliganContentCatalog.questionsForTopic("top_ge_lit").size)
        assertTrue(SaliganContentCatalog.questionsForMockExamPool(emptySet()).none { it.topicId == "top_ge_lit" })

        val geQuestionCount = geDomains.sumOf { SaliganContentCatalog.questionsForDomain(it.id).size }
        assertEquals(166, geQuestionCount)
    }

    @Test
    fun professionalEducationAndSocialStudiesMatchOfficialDomainsAndComingSoonFlags() {
        val peDomains = SaliganContentCatalog.domainsForComponent(BleptComponent.PROFESSIONAL_EDUCATION)
        assertEquals(listOf("PE-A", "PE-B", "PE-C", "PE-D", "PE-E"), peDomains.map { it.code })
        assertEquals(listOf(15, 30, 20, 15, 20), peDomains.map { it.tosWeightPercent })
        assertEquals(listOf(23, 45, 30, 22, 30), peDomains.map { it.mockItemCount })
        val peQuestionCount = peDomains.sumOf { SaliganContentCatalog.questionsForDomain(it.id).size }
        assertEquals(95, peQuestionCount)

        val comingSoonIds = setOf(
            "top_pe_community_leadership",
            "top_pe_methods",
            "top_pe_inclusive_ed",
            "top_pe_new_literacies",
            "top_pe_field_study",
            "top_pe_internship",
            "top_pe_action_research"
        )
        comingSoonIds.forEach { topicId ->
            val topic = SaliganContentCatalog.findTopic(topicId)
            assertNotNull("Expected coming-soon topic $topicId", topic)
            assertTrue("Expected isComingSoon=true on $topicId", topic!!.isComingSoon)
        }

        val ssDomains = SaliganContentCatalog.domainsForComponent(BleptComponent.SOCIAL_STUDIES)
        assertEquals(listOf("A", "B", "C", "D", "E", "F", "G", "H"), ssDomains.map { it.code })
        assertEquals(listOf(10, 15, 10, 10, 20, 15, 10, 10), ssDomains.map { it.tosWeightPercent })
        assertEquals(listOf(15, 23, 15, 15, 30, 22, 15, 15), ssDomains.map { it.mockItemCount })
        assertTrue(SaliganContentCatalog.findDomain("dom_ss_a")!!.topics.isEmpty())
    }

    @Test
    fun legacyDomainIdsResolveAndTopicIdsRemainPreserved() {
        assertEquals("dom_ss_g", SaliganContentCatalog.resolveDomainId("dom_foundations"))
        assertEquals("dom_ss_b", SaliganContentCatalog.resolveDomainId("dom_geography"))
        assertEquals("dom_ss_c", SaliganContentCatalog.resolveDomainId("dom_economics"))
        assertEquals("dom_ss_d", SaliganContentCatalog.resolveDomainId("dom_world_asian"))
        assertEquals("dom_ss_e", SaliganContentCatalog.resolveDomainId("dom_culture_society"))
        assertEquals("dom_ss_f", SaliganContentCatalog.resolveDomainId("dom_politics_gov"))
        assertEquals("dom_ss_e", SaliganContentCatalog.resolveDomainId("dom_philosophy"))
        assertEquals("dom_ge_b", SaliganContentCatalog.resolveDomainId("dom_gen_ed", "top_ge_ph_history"))
        assertEquals("dom_ge_c", SaliganContentCatalog.resolveDomainId("dom_gen_ed", "top_ge_art_appreciation"))
        assertEquals("dom_pe_d", SaliganContentCatalog.resolveDomainId("dom_prof_ed", "top_pe_assessment"))
        assertEquals("dom_ss_h", SaliganContentCatalog.resolveDomainId("dom_foundations", "top_fnd_research"))
    }

    @Test
    fun selectedAreaIdsFilterAcrossComponentsAccurately() {
        val singleTopic = SaliganContentCatalog.questionsForSelectedAreaIds(setOf("top_ge_comm_lit"))
        assertEquals(15, singleTopic.size)
        assertTrue(singleTopic.all { it.topicId == "top_ge_comm_lit" })

        val crossComponent = SaliganContentCatalog.questionsForSelectedAreaIds(
            setOf("top_ge_comm_lit", "top_pe_learning", "dom_ss_b")
        )
        val expected = SaliganContentCatalog.questionsForTopic("top_ge_comm_lit").size +
            SaliganContentCatalog.questionsForTopic("top_pe_learning").size +
            SaliganContentCatalog.questionsForDomain("dom_ss_b").size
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
