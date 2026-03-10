package com.linguaflow.app.data.repository

import com.linguaflow.app.data.local.CourseLoader
import com.linguaflow.app.data.local.ExerciseJson
import com.linguaflow.app.data.local.LessonJson
import com.linguaflow.app.data.local.dao.LessonDao
import com.linguaflow.app.data.local.entity.LessonEntity
import com.linguaflow.app.data.local.entity.LessonProgressEntity
import com.linguaflow.app.di.IoDispatcher
import com.linguaflow.app.domain.model.Exercise
import com.linguaflow.app.domain.model.ExerciseDifficulty
import com.linguaflow.app.domain.model.FillInBlankExercise
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.Lesson
import com.linguaflow.app.domain.model.LessonCompletionState
import com.linguaflow.app.domain.model.LessonType
import com.linguaflow.app.domain.model.ListeningExercise
import com.linguaflow.app.domain.model.MatchingExercise
import com.linguaflow.app.domain.model.MatchingPair
import com.linguaflow.app.domain.model.MultipleChoiceExercise
import com.linguaflow.app.domain.model.SpeakingExercise
import com.linguaflow.app.domain.model.TranslationExercise
import com.linguaflow.app.domain.repository.LessonRepository
import com.linguaflow.app.util.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LessonRepositoryImpl @Inject constructor(
    private val lessonDao: LessonDao,
    private val courseLoader: CourseLoader,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : LessonRepository {

    private val userId = "default_user"

    override fun getLessonsForUnit(unitId: String): Flow<List<Lesson>> = flow {
        // Search through all courses for the unit
        val lessons = courseLoader.loadAllCourses()
            .flatMap { it.units }
            .find { it.unitId == unitId }
            ?.lessons
            ?.map { it.toDomain(unitId) }
            ?: emptyList()
        emit(lessons)
    }.flowOn(ioDispatcher)

    override fun getLessonById(lessonId: String): Flow<Lesson?> = flow {
        // Search through all courses for the lesson
        val lesson = courseLoader.loadAllCourses()
            .flatMap { course -> 
                course.units.flatMap { unit -> 
                    unit.lessons.map { lesson -> lesson to unit.unitId }
                }
            }
            .find { (lesson, _) -> lesson.lessonId == lessonId }
            ?.let { (lesson, unitId) -> lesson.toDomain(unitId) }
        emit(lesson)
    }.flowOn(ioDispatcher)

    override fun getExercisesForLesson(lessonId: String): Flow<List<Exercise>> = flow {
        val exercises = courseLoader.loadAllCourses()
            .flatMap { course -> 
                course.units.flatMap { unit -> unit.lessons }
            }
            .find { it.lessonId == lessonId }
            ?.exercises
            ?.map { it.toDomain() }
            ?: emptyList()
        emit(exercises)
    }.flowOn(ioDispatcher)

    override fun getNextLesson(): Flow<Lesson?> = flow {
        // Get first uncompleted lesson from any course
        val allLessons = courseLoader.loadAllCourses()
            .flatMap { course -> 
                course.units.sortedBy { it.order }.flatMap { unit -> 
                    unit.lessons.sortedBy { it.order }.map { lesson -> lesson to unit.unitId }
                }
            }
        // Return first lesson for now - progress check would need DB
        val nextLesson = allLessons.firstOrNull()?.let { (lesson, unitId) -> lesson.toDomain(unitId) }
        emit(nextLesson)
    }.flowOn(ioDispatcher)

    override fun getReviewLessons(): Flow<List<Lesson>> = flow {
        // Return empty for now - would need spaced repetition logic
        emit(emptyList<Lesson>())
    }.flowOn(ioDispatcher)

    override suspend fun startLesson(lessonId: String): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            val progress = LessonProgressEntity(
                lessonId = lessonId,
                userId = userId,
                status = "IN_PROGRESS",
                currentExerciseIndex = 0,
                correctAnswers = 0,
                totalAnswered = 0,
                score = null,
                xpEarned = null,
                perfectScore = false,
                completedAt = null
            )
            lessonDao.upsertLessonProgress(progress)
            kotlin.Unit
        }
    }

    override suspend fun submitAnswer(
        lessonId: String,
        exerciseId: String,
        answer: String,
        isCorrect: Boolean,
        timeSpentSeconds: Int
    ): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            // Update progress
            kotlin.Unit
        }
    }

    override suspend fun completeLesson(
        lessonId: String,
        score: Float,
        xpEarned: Int,
        perfectScore: Boolean
    ): Result<LessonCompletionState.Completed> = withContext(ioDispatcher) {
        Result.runCatching {
            val completedAt = System.currentTimeMillis()
            lessonDao.completeLesson(lessonId, userId, score, xpEarned, perfectScore, completedAt)
            
            LessonCompletionState.Completed(
                score = score,
                xpEarned = xpEarned,
                perfectScore = perfectScore,
                completedAt = completedAt
            )
        }
    }

    override fun getLessonProgress(lessonId: String): Flow<LessonCompletionState> {
        return lessonDao.getLessonProgress(lessonId, userId)
            .map { entity ->
                when (entity?.status) {
                    "IN_PROGRESS" -> LessonCompletionState.InProgress(
                        currentExerciseIndex = entity.currentExerciseIndex,
                        correctAnswers = entity.correctAnswers,
                        totalAnswered = entity.totalAnswered
                    )
                    "COMPLETED" -> LessonCompletionState.Completed(
                        score = entity.score ?: 0f,
                        xpEarned = entity.xpEarned ?: 0,
                        perfectScore = entity.perfectScore,
                        completedAt = entity.completedAt ?: 0
                    )
                    else -> LessonCompletionState.NotStarted
                }
            }
            .flowOn(ioDispatcher)
    }

    override suspend fun resetLessonProgress(lessonId: String): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            lessonDao.resetProgress(lessonId, userId)
            kotlin.Unit
        }
    }

    // Mapping functions
    private fun LessonEntity.toDomain(): Lesson {
        return Lesson(
            id = id,
            unitId = unitId,
            title = title,
            description = description,
            orderIndex = orderIndex,
            exercises = emptyList(),
            xpReward = xpReward,
            estimatedDuration = Duration.ofMinutes(estimatedDurationMinutes.toLong()),
            lessonType = LessonType.valueOf(lessonType),
            requiredCorrectAnswers = requiredCorrectAnswers,
            isUnlocked = true,
            completionState = LessonCompletionState.NotStarted
        )
    }
    
    private fun LessonJson.toDomain(unitId: String): Lesson {
        return Lesson(
            id = lessonId,
            unitId = unitId,
            title = title,
            description = description,
            orderIndex = order,
            exercises = exercises.map { it.toDomain() },
            xpReward = xpReward,
            estimatedDuration = Duration.ofMinutes(5),
            lessonType = LessonType.VOCABULARY,
            requiredCorrectAnswers = (exercises.size * 0.8).toInt().coerceAtLeast(1),
            isUnlocked = order == 0,
            completionState = LessonCompletionState.NotStarted
        )
    }
    
    private fun ExerciseJson.toDomain(): Exercise {
        val diff = when (difficulty.lowercase()) {
            "easy" -> ExerciseDifficulty.EASY
            "medium" -> ExerciseDifficulty.MEDIUM
            "hard" -> ExerciseDifficulty.HARD
            "expert" -> ExerciseDifficulty.EXPERT
            else -> ExerciseDifficulty.MEDIUM
        }
        
        return when (type.lowercase()) {
            "translation" -> TranslationExercise(
                id = exerciseId,
                instructions = instructions,
                xpValue = xpValue,
                difficulty = diff,
                sourceText = data["sourceText"]?.toString() ?: "",
                sourceLanguage = Language.GERMAN,
                targetLanguage = Language.RUSSIAN,
                correctTranslation = data["correctTranslation"]?.toString() ?: "",
                acceptedTranslations = (data["alternatives"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                wordBank = (data["wordBank"] as? List<*>)?.mapNotNull { it?.toString() }
            )
            "multiplechoice", "multiple_choice" -> MultipleChoiceExercise(
                id = exerciseId,
                instructions = instructions,
                xpValue = xpValue,
                difficulty = diff,
                question = data["question"]?.toString() ?: "",
                options = (data["options"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                correctOptionIndex = (data["correctIndex"] as? Number)?.toInt() ?: 0,
                imageUrl = data["imageUrl"]?.toString(),
                audioUrl = data["audioUrl"]?.toString()
            )
            "fillblank", "fill_blank", "fillinblank" -> FillInBlankExercise(
                id = exerciseId,
                instructions = instructions,
                xpValue = xpValue,
                difficulty = diff,
                sentence = data["sentence"]?.toString() ?: "",
                correctAnswer = data["correctAnswer"]?.toString() ?: "",
                acceptedAnswers = (data["alternatives"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                hint = data["hint"]?.toString(),
                wordBank = (data["wordBank"] as? List<*>)?.mapNotNull { it?.toString() }
            )
            "listening" -> ListeningExercise(
                id = exerciseId,
                instructions = instructions,
                xpValue = xpValue,
                difficulty = diff,
                audioUrl = data["audioUrl"]?.toString() ?: "",
                transcription = data["transcription"]?.toString() ?: "",
                question = data["question"]?.toString() ?: "",
                options = (data["options"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                correctOptionIndex = (data["correctIndex"] as? Number)?.toInt() ?: 0,
                playbackSpeed = 1.0f
            )
            "speaking" -> SpeakingExercise(
                id = exerciseId,
                instructions = instructions,
                xpValue = xpValue,
                difficulty = diff,
                textToSpeak = data["targetPhrase"]?.toString() ?: "",
                audioUrl = data["audioUrl"]?.toString() ?: "",
                phoneticTranscription = data["transliteration"]?.toString(),
                minimumAccuracyScore = 0.7f
            )
            "matching" -> {
                @Suppress("UNCHECKED_CAST")
                val pairsData = data["pairs"] as? List<Map<String, Any?>> ?: emptyList()
                MatchingExercise(
                    id = exerciseId,
                    instructions = instructions,
                    xpValue = xpValue,
                    difficulty = diff,
                    pairs = pairsData.map { pairMap ->
                        MatchingPair(
                            left = pairMap["left"]?.toString() ?: "",
                            right = pairMap["right"]?.toString() ?: "",
                            leftAudioUrl = null,
                            rightAudioUrl = null
                        )
                    }
                )
            }
            else -> TranslationExercise(
                id = exerciseId,
                instructions = instructions,
                xpValue = xpValue,
                difficulty = diff,
                sourceText = data["sourceText"]?.toString() ?: data["question"]?.toString() ?: "",
                sourceLanguage = Language.GERMAN,
                targetLanguage = Language.RUSSIAN,
                correctTranslation = data["correctTranslation"]?.toString() ?: data["correctAnswer"]?.toString() ?: "",
                acceptedTranslations = (data["alternatives"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                wordBank = null
            )
        }
    }
}
