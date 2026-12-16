package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.saliganBaseBackground
import com.example.ui.viewmodel.CustomContentEditorMode
import com.example.ui.viewmodel.CustomContentUiState
import com.example.ui.viewmodel.CustomContentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomContentScreen(
    state: CustomContentUiState,
    viewModel: CustomContentViewModel,
    onSavedAndExit: (String) -> Unit,
    onBack: () -> Unit
) {
    val canReturnToLesson = state.editorMode == CustomContentEditorMode.QUESTION_EDITOR &&
        state.questionDraft.returnToLessonEditor

    BackHandler(enabled = canReturnToLesson) {
        viewModel.returnToLessonEditorFromQuestion()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.editorStatusMessage) {
        val msg = state.editorStatusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearEditorStatusMessage()
        }
    }

    LaunchedEffect(state.completedExitMessage) {
        val msg = state.completedExitMessage
        if (msg != null) {
            viewModel.consumeCompletedExitMessage()
            onSavedAndExit(msg)
        }
    }

    val topTitle = when (state.editorMode) {
        CustomContentEditorMode.QUESTION_EDITOR ->
            if (state.questionDraft.editingId == null) "New Question" else "Edit Question"
        CustomContentEditorMode.LESSON_EDITOR ->
            if (state.lessonDraft.isNew) "New Study Module" else "Edit Study Module"
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .saliganBaseBackground(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(topTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (canReturnToLesson) {
                                viewModel.returnToLessonEditorFromQuestion()
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("custom_content_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (state.editorMode) {
                CustomContentEditorMode.QUESTION_EDITOR -> {
                    QuestionEditorContent(
                        draft = state.questionDraft,
                        liveWarnings = state.questionLiveWarnings,
                        customContentRevision = state.customContentRevision,
                        onSelectComponent = viewModel::updateQuestionComponent,
                        onSelectDomain = viewModel::selectQuestionDomain,
                        onSelectSyllabusTopic = viewModel::selectQuestionSyllabusTopic,
                        onSubjectNameChange = viewModel::updateQuestionSubjectName,
                        onTosTopicChange = viewModel::updateQuestionTosTopic,
                        onCompetencyCodeChange = viewModel::updateQuestionCompetencyCode,
                        onSelectCognitiveLevel = viewModel::updateQuestionCognitiveLevel,
                        onSelectReviewStatus = viewModel::updateQuestionReviewStatus,
                        onStemChange = viewModel::updateQuestionStem,
                        onChoiceChange = viewModel::updateQuestionChoice,
                        onSelectCorrectIndex = viewModel::updateQuestionCorrectIndex,
                        onRationaleChange = viewModel::updateQuestionRationale,
                        onSelectDifficulty = viewModel::updateQuestionDifficulty,
                        onReferenceHintChange = viewModel::updateQuestionReferenceHint,
                        onSave = viewModel::saveQuestionDraft,
                        onSaveAndApprove = viewModel::saveAndApproveQuestionDraft,
                        onCancel = {
                            if (canReturnToLesson) {
                                viewModel.returnToLessonEditorFromQuestion()
                            } else {
                                onBack()
                            }
                        }
                    )
                }

                CustomContentEditorMode.LESSON_EDITOR -> {
                    LessonEditorContent(
                        draft = state.lessonDraft,
                        linkedQuestionsCount = state.lessonLinkedCheckQuestionsCount,
                        liveWarnings = state.lessonLiveWarnings,
                        customContentRevision = state.customContentRevision,
                        viewModel = viewModel,
                        onSave = viewModel::saveLessonDraft,
                        onCancel = onBack
                    )
                }
            }
        }
    }
}
