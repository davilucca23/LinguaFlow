package com.linguaflow.app.domain.model

import java.time.Duration

/**
 * Domain model representing a lesson.
 * Contains exercises and tracks completion state.
 */
data class Lesson(
    val id: String,
    val unitId: String,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val exercises: List<Exercise>,
    val xpReward: Int,
    val estimatedDuration: Duration,
    val lessonType: LessonType,
    val requiredCorrectAnswers: Int,
    val isUnlocked: Boolean,
    val completionState: LessonCompletionState
)

/**
 * Different types of lessons.
 */
enum class LessonType(val displayName: String, val iconEmoji: String) {
    VOCABULARY("Vocabulary", "📚"),
    GRAMMAR("Grammar", "📝"),
    LISTENING("Listening", "🎧"),
    SPEAKING("Speaking", "🎤"),
    READING("Reading", "📖"),
    CONVERSATION("Conversation", "💬"),
    REVIEW("Review", "🔄"),
    TEST("Test", "✅")
}

/**
 * Completion state for a lesson.
 */
sealed interface LessonCompletionState {
    data object NotStarted : LessonCompletionState
    data class InProgress(
        val currentExerciseIndex: Int,
        val correctAnswers: Int,
        val totalAnswered: Int
    ) : LessonCompletionState
    data class Completed(
        val score: Float,
        val xpEarned: Int,
        val perfectScore: Boolean,
        val completedAt: Long
    ) : LessonCompletionState
}

/**
 * Base interface for all exercise types.
 */
sealed interface Exercise {
    val id: String
    val instructions: String
    val xpValue: Int
    val difficulty: ExerciseDifficulty
}

enum class ExerciseDifficulty(val multiplier: Float) {
    EASY(0.8f),
    MEDIUM(1.0f),
    HARD(1.3f),
    EXPERT(1.5f)
}

/**
 * Multiple choice question exercise.
 */
data class MultipleChoiceExercise(
    override val id: String,
    override val instructions: String,
    override val xpValue: Int,
    override val difficulty: ExerciseDifficulty,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val imageUrl: String?,
    val audioUrl: String?
) : Exercise

/**
 * Fill in the blank exercise.
 */
data class FillInBlankExercise(
    override val id: String,
    override val instructions: String,
    override val xpValue: Int,
    override val difficulty: ExerciseDifficulty,
    val sentence: String, // Contains ___ for blank
    val correctAnswer: String,
    val acceptedAnswers: List<String>,
    val hint: String?,
    val wordBank: List<String>? // Optional word bank for easier mode
) : Exercise

/**
 * Listening comprehension exercise.
 */
data class ListeningExercise(
    override val id: String,
    override val instructions: String,
    override val xpValue: Int,
    override val difficulty: ExerciseDifficulty,
    val audioUrl: String,
    val transcription: String,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val playbackSpeed: Float
) : Exercise

/**
 * Translation exercise.
 */
data class TranslationExercise(
    override val id: String,
    override val instructions: String,
    override val xpValue: Int,
    override val difficulty: ExerciseDifficulty,
    val sourceText: String,
    val sourceLanguage: Language,
    val targetLanguage: Language,
    val correctTranslation: String,
    val acceptedTranslations: List<String>,
    val wordBank: List<String>?
) : Exercise

/**
 * Speaking/pronunciation exercise.
 */
data class SpeakingExercise(
    override val id: String,
    override val instructions: String,
    override val xpValue: Int,
    override val difficulty: ExerciseDifficulty,
    val textToSpeak: String,
    val audioUrl: String, // Native speaker reference
    val phoneticTranscription: String?,
    val minimumAccuracyScore: Float
) : Exercise

/**
 * Word matching exercise (connect pairs).
 */
data class MatchingExercise(
    override val id: String,
    override val instructions: String,
    override val xpValue: Int,
    override val difficulty: ExerciseDifficulty,
    val pairs: List<MatchingPair>
) : Exercise

data class MatchingPair(
    val left: String,
    val right: String,
    val leftAudioUrl: String?,
    val rightAudioUrl: String?
)

/**
 * Word arrangement exercise (build a sentence).
 */
data class ArrangementExercise(
    override val id: String,
    override val instructions: String,
    override val xpValue: Int,
    override val difficulty: ExerciseDifficulty,
    val correctSentence: String,
    val shuffledWords: List<String>,
    val distractorWords: List<String>,
    val translation: String
) : Exercise

/**
 * Image-based vocabulary exercise.
 */
data class ImageExercise(
    override val id: String,
    override val instructions: String,
    override val xpValue: Int,
    override val difficulty: ExerciseDifficulty,
    val imageUrl: String,
    val correctWord: String,
    val options: List<String>,
    val audioUrl: String?
) : Exercise
