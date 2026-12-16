package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.SaliganContentCatalog
import com.example.data.local.OfflinePageStorage
import com.example.data.local.QuestionStatEntity
import com.example.data.local.SaliganDatabase
import com.example.data.local.TopicProgressEntity
import com.example.data.repository.SaliganRepository
import com.example.domain.model.BleptComponent
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeComponentAnalyticsTest {

    private lateinit var context: Context
    private lateinit var db: SaliganDatabase
    private lateinit var repo: SaliganRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SaliganDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SaliganRepository(db.saliganDao(), OfflinePageStorage(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun computeComponentAnalyticsReflectsTopicsMasteryAndWeightedGwa() = runBlocking {
        val geDomains = SaliganContentCatalog.domainsForComponent(BleptComponent.GENERAL_EDUCATION)
        val geTopics = geDomains.flatMap { it.topics }.filter { !it.isSupplementary && !it.isComingSoon }
        val geDomainIds = geDomains.map { it.id }.toSet()
        val geQuestions = repo.allQuestions.filter {
            SaliganContentCatalog.resolveDomainId(it.domainId, it.topicId) in geDomainIds &&
                !SaliganContentCatalog.isSupplementaryTopic(it.topicId)
        }

        val topicProgress = geTopics.associate { t ->
            t.id to TopicProgressEntity(topicId = t.id, isReviewed = true)
        }
        val questionStats = geQuestions.associate { q ->
            q.id to QuestionStatEntity(
                questionId = q.id,
                domainId = q.domainId,
                attempts = 1,
                correctCount = 1,
                lastAnsweredCorrect = true,
                topicId = q.topicId
            )
        }

        val geAnalytics = repo.computeComponentAnalytics(
            component = BleptComponent.GENERAL_EDUCATION,
            topicProgress = topicProgress,
            questionStats = questionStats
        )

        assertEquals(100, geAnalytics.progressPercent)
        assertEquals(geTopics.size, geAnalytics.topicsReviewed)
        assertEquals(geTopics.size, geAnalytics.totalTopics)
        assertEquals(geQuestions.size, geAnalytics.questionsMastered)
        assertEquals(geQuestions.size, geAnalytics.totalQuestions)
        assertEquals(20.0, geAnalytics.gwaContribution, 0.01)

        val peAnalytics = repo.computeComponentAnalytics(
            component = BleptComponent.PROFESSIONAL_EDUCATION,
            topicProgress = emptyMap(),
            questionStats = emptyMap()
        )
        assertEquals(0, peAnalytics.progressPercent)
        assertTrue(peAnalytics.totalTopics > 0)
        assertTrue(peAnalytics.totalQuestions > 0)
        assertEquals(0.0, peAnalytics.gwaContribution, 0.01)
    }
}
