package com.linguaflow.app.presentation.ui.screens.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.linguaflow.app.domain.model.ArrangementExercise
import com.linguaflow.app.domain.model.Exercise
import com.linguaflow.app.domain.model.ExerciseDifficulty
import com.linguaflow.app.domain.model.FillInBlankExercise
import com.linguaflow.app.domain.model.ImageExercise
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.Lesson
import com.linguaflow.app.domain.model.LessonCompletionState
import com.linguaflow.app.domain.model.LessonType
import com.linguaflow.app.domain.model.ListeningExercise
import com.linguaflow.app.domain.model.MatchingExercise
import com.linguaflow.app.domain.model.MultipleChoiceExercise
import com.linguaflow.app.domain.model.SpeakingExercise
import com.linguaflow.app.domain.model.TranslationExercise
import com.linguaflow.app.domain.repository.LessonRepository
import com.linguaflow.app.domain.usecase.lesson.CompleteLessonUseCase
import com.linguaflow.app.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import javax.inject.Inject

/**
 * ViewModel for the Lesson/Exercise screen.
 */
@HiltViewModel
class LessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val lessonRepository: LessonRepository,
    private val completeLessonUseCase: CompleteLessonUseCase
) : ViewModel() {

    private val lessonId: String = savedStateHandle.get<String>("lessonId") ?: ""

    private val _uiState = MutableStateFlow(LessonUiState())
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    init {
        loadLesson()
    }

    private fun loadLesson() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                lessonRepository.getLessonById(lessonId)
                    .collect { lesson ->
                        if (lesson != null && lesson.exercises.isNotEmpty()) {
                            _uiState.update {
                                it.copy(
                                    lesson = lesson,
                                    exercises = lesson.exercises,
                                    currentExerciseIndex = 0,
                                    isLoading = false
                                )
                            }
                        } else {
                            // Lesson not found or has no exercises - use demo data
                            loadDemoLesson()
                        }
                    }
            } catch (e: Exception) {
                loadDemoLesson()
            }
        }
    }

    private fun loadDemoLesson() {
        val demoExercises = createDemoExercises()
        val demoLesson = Lesson(
            id = lessonId,
            unitId = "demo_unit",
            title = getDemoLessonTitle(lessonId),
            description = "Demo-Lektion",
            orderIndex = 0,
            exercises = demoExercises,
            xpReward = 10,
            estimatedDuration = Duration.ofMinutes(5),
            lessonType = LessonType.VOCABULARY,
            requiredCorrectAnswers = 5,
            isUnlocked = true,
            completionState = LessonCompletionState.NotStarted
        )
        
        _uiState.update {
            it.copy(
                lesson = demoLesson,
                exercises = demoExercises,
                currentExerciseIndex = 0,
                isLoading = false,
                error = null
            )
        }
    }

    private fun getDemoLessonTitle(id: String): String {
        return when {
            id.contains("1_1") -> "Hallo & Tschüss"
            id.contains("1_2") -> "Wie geht's?"
            id.contains("1_3") -> "Sich vorstellen"
            id.contains("1_4") -> "Zahlen 1-10"
            id.contains("2_1") -> "Die Familie"
            id.contains("2_2") -> "Mein Freund"
            id.contains("3_1") -> "Frühstück"
            else -> "Lektion"
        }
    }

    private fun createDemoExercises(): List<Exercise> {
        return listOf(
            MultipleChoiceExercise(
                id = "ex_1",
                instructions = "Was bedeutet 'Hello'?",
                xpValue = 10,
                difficulty = ExerciseDifficulty.EASY,
                question = "Hello",
                options = listOf("Hallo", "Tschüss", "Danke", "Bitte"),
                correctOptionIndex = 0,
                imageUrl = null,
                audioUrl = null
            ),
            MultipleChoiceExercise(
                id = "ex_2",
                instructions = "Was bedeutet 'Goodbye'?",
                xpValue = 10,
                difficulty = ExerciseDifficulty.EASY,
                question = "Goodbye",
                options = listOf("Hallo", "Tschüss", "Danke", "Bitte"),
                correctOptionIndex = 1,
                imageUrl = null,
                audioUrl = null
            ),
            MultipleChoiceExercise(
                id = "ex_3",
                instructions = "Wie sagt man 'Danke' auf Englisch?",
                xpValue = 10,
                difficulty = ExerciseDifficulty.EASY,
                question = "Danke",
                options = listOf("Please", "Sorry", "Thank you", "Hello"),
                correctOptionIndex = 2,
                imageUrl = null,
                audioUrl = null
            ),
            TranslationExercise(
                id = "ex_4",
                instructions = "Übersetze ins Englische",
                xpValue = 15,
                difficulty = ExerciseDifficulty.MEDIUM,
                sourceText = "Guten Morgen",
                correctTranslation = "Good morning",
                acceptedTranslations = listOf("Good morning", "good morning"),
                sourceLanguage = Language.GERMAN,
                targetLanguage = Language.ENGLISH,
                wordBank = listOf("Good", "morning", "night", "evening")
            ),
            MultipleChoiceExercise(
                id = "ex_5",
                instructions = "Was bedeutet 'How are you?'",
                xpValue = 10,
                difficulty = ExerciseDifficulty.EASY,
                question = "How are you?",
                options = listOf("Wie heißt du?", "Wie geht es dir?", "Wo wohnst du?", "Was machst du?"),
                correctOptionIndex = 1,
                imageUrl = null,
                audioUrl = null
            )
        )
    }

    fun submitAnswer(answer: String) {
        val currentExercise = _uiState.value.currentExercise ?: return
        val isCorrect = checkAnswer(currentExercise, answer)

        _uiState.update {
            it.copy(
                lastAnswerCorrect = isCorrect,
                showFeedback = true,
                correctAnswers = if (isCorrect) it.correctAnswers + 1 else it.correctAnswers,
                totalAnswered = it.totalAnswered + 1,
                selectedAnswer = answer
            )
        }

        if (isCorrect) {
            // Add XP for correct answer
            _uiState.update { it.copy(xpEarned = it.xpEarned + 10) }
        }
    }

    private fun checkAnswer(exercise: Exercise, answer: String): Boolean {
        return when (exercise) {
            is MultipleChoiceExercise -> {
                val correctOption = exercise.options.getOrNull(exercise.correctOptionIndex) ?: ""
                correctOption.equals(answer, ignoreCase = true)
            }
            is FillInBlankExercise -> {
                val acceptableAnswers = exercise.acceptedAnswers + exercise.correctAnswer
                acceptableAnswers.any { it.equals(answer.trim(), ignoreCase = true) }
            }
            is TranslationExercise -> {
                val acceptableAnswers = exercise.acceptedTranslations + exercise.correctTranslation
                acceptableAnswers.any { it.equals(answer.trim(), ignoreCase = true) }
            }
            is ListeningExercise -> {
                val correctOption = exercise.options.getOrNull(exercise.correctOptionIndex) ?: ""
                correctOption.equals(answer.trim(), ignoreCase = true)
            }
            is SpeakingExercise -> {
                // For speaking, we'd use speech recognition. Simplified: basic comparison
                exercise.textToSpeak.equals(answer.trim(), ignoreCase = true)
            }
            is MatchingExercise -> {
                // Matching is handled differently - pairs should be checked
                true // Simplified for now
            }
            is ArrangementExercise -> {
                exercise.correctSentence.equals(answer.trim(), ignoreCase = true)
            }
            is ImageExercise -> {
                exercise.correctWord.equals(answer, ignoreCase = true)
            }
        }
    }

    fun proceedToNext() {
        val currentIndex = _uiState.value.currentExerciseIndex
        val exercises = _uiState.value.exercises

        _uiState.update { it.copy(showFeedback = false, selectedAnswer = null) }

        if (currentIndex < exercises.size - 1) {
            _uiState.update { it.copy(currentExerciseIndex = currentIndex + 1) }
        } else {
            // Lesson complete
            completeLesson()
        }
    }

    private fun completeLesson() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCompleting = true) }

            val state = _uiState.value
            val accuracy = if (state.totalAnswered > 0) {
                state.correctAnswers.toFloat() / state.totalAnswered
            } else 0f

            completeLessonUseCase(
                lessonId = lessonId,
                language = Language.ENGLISH, // Default, should be from lesson context
                score = accuracy,
                xpEarned = state.xpEarned,
                perfectScore = accuracy >= 1f,
                timeSpentMinutes = 5 // Simplified, should track actual time
            )

            _uiState.update {
                it.copy(
                    isCompleting = false,
                    isLessonComplete = true,
                    finalAccuracy = accuracy
                )
            }
        }
    }

    fun retryLesson() {
        _uiState.update {
            it.copy(
                currentExerciseIndex = 0,
                correctAnswers = 0,
                totalAnswered = 0,
                xpEarned = 0,
                isLessonComplete = false,
                showFeedback = false,
                selectedAnswer = null
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

/**
 * UI state for the Lesson screen.
 */
data class LessonUiState(
    val lesson: Lesson? = null,
    val exercises: List<Exercise> = emptyList(),
    val currentExerciseIndex: Int = 0,
    val correctAnswers: Int = 0,
    val totalAnswered: Int = 0,
    val xpEarned: Int = 0,
    val selectedAnswer: String? = null,
    val lastAnswerCorrect: Boolean? = null,
    val showFeedback: Boolean = false,
    val isLoading: Boolean = false,
    val isCompleting: Boolean = false,
    val isLessonComplete: Boolean = false,
    val finalAccuracy: Float = 0f,
    val error: String? = null
) {
    val currentExercise: Exercise?
        get() = exercises.getOrNull(currentExerciseIndex)

    val progress: Float
        get() = if (exercises.isNotEmpty()) {
            (currentExerciseIndex + 1).toFloat() / exercises.size
        } else 0f

    val progressText: String
        get() = "${currentExerciseIndex + 1}/${exercises.size}"
}
