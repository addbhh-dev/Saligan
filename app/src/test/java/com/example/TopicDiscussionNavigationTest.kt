package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.domain.model.BleptComponent
import com.example.domain.model.KeyTerm
import com.example.domain.model.NoteSection
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic
import com.example.ui.screens.TopicDetailScreen
import com.example.ui.theme.SaliganTheme
import com.example.ui.viewmodel.TopicDetailUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TopicDiscussionNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val sampleDomain = SyllabusDomain(
        id = "dom_ge_b",
        code = "GE-B",
        title = "Philippine History & Rizal",
        shortTitle = "History",
        tosWeightPercent = 20,
        description = "Readings in Philippine History",
        topics = emptyList(),
        component = BleptComponent.GENERAL_EDUCATION
    )

    private fun richTopic(): SyllabusTopic = SyllabusTopic(
        id = "topic_ge_history_rich",
        domainId = sampleDomain.id,
        code = "GE-B1",
        title = "Readings in Philippine History",
        summary = "Primary vs. secondary sources and historical criticism.",
        estimatedMinutes = 15,
        studyNotes = StudyNoteContent(
            overview = "Overview fallback",
            sections = emptyList()
        ),
        keyTerms = listOf(
            KeyTerm(
                term = "External Criticism",
                definition = "Examines the physical authenticity and provenance of a historical document."
            )
        ),
        boardTips = listOf("Check whether the question tests authenticity or credibility."),
        richContent = RichLessonContent(
            hook = "Two letters claim to be written in 1896. How do historians verify which is genuine?",
            objectives = listOf("Distinguish internal from external criticism."),
            sections = listOf(
                RichLessonSection(
                    type = RichSectionType.DEFINE,
                    heading = "Primary and Secondary Sources",
                    paragraphs = listOf(
                        "Primary sources provide first-hand testimony created during the event, verified through External Criticism."
                    ),
                    example = "Pigafetta's chronicle is a primary account of the 1521 expedition.",
                    quickCheck = RichQuickCheck(
                        question = "Which criticism checks paper age and handwriting?",
                        answer = "External criticism checks physical authenticity."
                    )
                ),
                RichLessonSection(
                    type = RichSectionType.EXPLAIN,
                    heading = "Internal Criticism of Testimony",
                    paragraphs = listOf(
                        "Internal criticism evaluates author bias, motive, and factual consistency."
                    )
                )
            )
        )
    )

    private fun basicTopic(): SyllabusTopic = SyllabusTopic(
        id = "topic_basic_notes",
        domainId = sampleDomain.id,
        code = "GE-B2",
        title = "Contemporary World Basics",
        summary = "Core globalization notes.",
        estimatedMinutes = 10,
        studyNotes = StudyNoteContent(
            overview = "Globalization links economies, states, and cultures.",
            sections = listOf(
                NoteSection(
                    heading = "Economic Integration",
                    bulletPoints = listOf(
                        "Free Trade: Reduction of tariffs among partner states.",
                        "Supply Chains: Cross-border manufacturing networks."
                    )
                ),
                NoteSection(
                    heading = "Global Governance",
                    bulletPoints = listOf(
                        "United Nations: Intergovernmental body for peace and security."
                    )
                )
            )
        ),
        keyTerms = emptyList(),
        boardTips = emptyList()
    )

    @Test
    fun richLessonShowsTopicButtonsOpensSingleDiscussionAndPreservesStageQuickCheckAndBack() {
        var subjectBackCount = 0
        val topic = richTopic()

        composeRule.setContent {
            SaliganTheme {
                TopicDetailScreen(
                    state = TopicDetailUiState(
                        topic = topic,
                        domain = sampleDomain
                    ),
                    onBack = { subjectBackCount++ },
                    onToggleReviewed = {},
                    onToggleBookmark = {},
                    onSaveNote = {},
                    onDrillTopic = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Buttons labeled "Topic [number]: [heading]" are shown; inline paragraphs are not shown
        composeRule.onNodeWithTag("topic_detail_list")
            .performScrollToNode(hasTestTag("topic_discussion_button_1"))
        composeRule.onNodeWithTag("topic_discussion_button_1").assertIsDisplayed()
        composeRule.onNodeWithText("Topic 1: Primary and Secondary Sources").assertIsDisplayed()

        composeRule.onNodeWithTag("topic_detail_list")
            .performScrollToNode(hasTestTag("topic_discussion_button_2"))
        composeRule.onNodeWithTag("topic_discussion_button_2").assertIsDisplayed()
        composeRule.onNodeWithText("Topic 2: Internal Criticism of Testimony").assertIsDisplayed()
        assertTrue(
            composeRule.onAllNodesWithText("Pigafetta's chronicle is a primary account of the 1521 expedition.")
                .fetchSemanticsNodes().isEmpty()
        )

        // Open Topic 1 discussion full-screen
        composeRule.onNodeWithTag("topic_detail_list")
            .performScrollToNode(hasTestTag("topic_discussion_button_1"))
        composeRule.onNodeWithTag("topic_discussion_button_1").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("topic_discussion_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("topic_discussion_back_to_topics_button").assertIsDisplayed()
        composeRule.onNodeWithText("Pigafetta's chronicle is a primary account of the 1521 expedition.")
            .assertIsDisplayed()
        // Topic 2's discussion must NOT be shown on Topic 1's screen
        assertTrue(
            composeRule.onAllNodesWithText("Internal criticism evaluates author bias, motive, and factual consistency.")
                .fetchSemanticsNodes().isEmpty()
        )

        // Reveal quick check inside Topic 1 -> reveals answer and marks stage complete
        composeRule.onNodeWithTag("topic_discussion_list")
            .performScrollToNode(hasTestTag("rich_quick_check_btn_0"))
        composeRule.onNodeWithTag("rich_quick_check_btn_0").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("topic_discussion_list")
            .performScrollToNode(hasTestTag("rich_quick_check_answer_0"))
        composeRule.onNodeWithText("External criticism checks physical authenticity.").assertIsDisplayed()
        composeRule.onNodeWithTag("topic_discussion_list")
            .performScrollToNode(hasTestTag("rich_section_done_define"))
        composeRule.onNodeWithText("Read").assertIsDisplayed()

        // Tap "Back to topics" -> returns to subject screen without firing onBack
        composeRule.onNodeWithTag("topic_discussion_back_to_topics_button").performClick()
        composeRule.waitForIdle()
        assertEquals(0, subjectBackCount)
        composeRule.onNodeWithTag("topic_discussion_button_1").assertIsDisplayed()
        composeRule.onNodeWithText("Read").assertIsDisplayed()

        // Open Topic 2 and press device back -> returns to topic list at Topic 2, not out of subject
        composeRule.onNodeWithTag("topic_detail_list")
            .performScrollToNode(hasTestTag("topic_discussion_button_2"))
        composeRule.onNodeWithTag("topic_discussion_button_2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Internal criticism evaluates author bias, motive, and factual consistency.")
            .assertIsDisplayed()

        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
        assertEquals(0, subjectBackCount)
        composeRule.onNodeWithTag("topic_discussion_button_2").assertIsDisplayed()

        // Open Table of Contents and launch Topic 1 directly
        composeRule.onNodeWithTag("topic_toc_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("toc_topic_discussion_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("topic_discussion_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Pigafetta's chronicle is a primary account of the 1521 expedition.")
            .assertIsDisplayed()
    }

    @Test
    fun basicStudyNotesShowsTopicButtonsAndOpensOnlySelectedDiscussion() {
        var subjectBackCount = 0
        val topic = basicTopic()

        composeRule.setContent {
            SaliganTheme {
                TopicDetailScreen(
                    state = TopicDetailUiState(
                        topic = topic,
                        domain = sampleDomain
                    ),
                    onBack = { subjectBackCount++ },
                    onToggleReviewed = {},
                    onToggleBookmark = {},
                    onSaveNote = {},
                    onDrillTopic = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("topic_detail_list")
            .performScrollToNode(hasTestTag("topic_discussion_button_1"))
        composeRule.onNodeWithTag("topic_discussion_button_1").assertIsDisplayed()
        composeRule.onNodeWithText("Topic 1: Economic Integration").assertIsDisplayed()

        composeRule.onNodeWithTag("topic_detail_list")
            .performScrollToNode(hasTestTag("topic_discussion_button_2"))
        composeRule.onNodeWithTag("topic_discussion_button_2").assertIsDisplayed()
        composeRule.onNodeWithText("Topic 2: Global Governance").assertIsDisplayed()

        // Open Topic 2 discussion
        composeRule.onNodeWithTag("topic_discussion_button_2").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("topic_discussion_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Topic 2: Global Governance").assertIsDisplayed()
        composeRule.onNodeWithText("United Nations: Intergovernmental body for peace and security.")
            .assertIsDisplayed()
        assertTrue(
            composeRule.onAllNodesWithText("Free Trade: Reduction of tariffs among partner states.")
                .fetchSemanticsNodes().isEmpty()
        )

        // Tap bottom "Back to topics" button -> returns to subject topic list at Topic 2
        composeRule.onNodeWithTag("topic_discussion_list")
            .performScrollToNode(hasTestTag("topic_discussion_bottom_back_button"))
        composeRule.onNodeWithTag("topic_discussion_bottom_back_button").performClick()
        composeRule.waitForIdle()
        assertEquals(0, subjectBackCount)
        composeRule.onNodeWithTag("topic_discussion_button_2").assertIsDisplayed()
    }
}
