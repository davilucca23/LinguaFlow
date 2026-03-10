package com.linguaflow.app.data.repository

import com.linguaflow.app.data.local.CourseLoader
import com.linguaflow.app.data.local.CourseJson
import com.linguaflow.app.data.local.UnitJson
import com.linguaflow.app.data.local.LessonJson
import com.linguaflow.app.data.local.ExerciseJson
import com.linguaflow.app.data.local.dao.CourseDao
import com.linguaflow.app.data.local.entity.CourseEntity
import com.linguaflow.app.data.local.entity.UnitEntity
import com.linguaflow.app.data.remote.api.LinguaFlowApi
import com.linguaflow.app.di.IoDispatcher
import com.linguaflow.app.domain.model.Course
import com.linguaflow.app.domain.model.CourseDifficulty
import com.linguaflow.app.domain.model.Exercise
import com.linguaflow.app.domain.model.ExerciseDifficulty
import com.linguaflow.app.domain.model.FillInBlankExercise
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.LearningUnit
import com.linguaflow.app.domain.model.Lesson
import com.linguaflow.app.domain.model.LessonCompletionState
import com.linguaflow.app.domain.model.LessonType
import com.linguaflow.app.domain.model.ListeningExercise
import com.linguaflow.app.domain.model.MatchingExercise
import com.linguaflow.app.domain.model.MatchingPair
import com.linguaflow.app.domain.model.MultipleChoiceExercise
import com.linguaflow.app.domain.model.SpeakingExercise
import com.linguaflow.app.domain.model.TranslationExercise
import com.linguaflow.app.domain.repository.CourseRepository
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
class CourseRepositoryImpl @Inject constructor(
    private val courseDao: CourseDao,
    private val courseLoader: CourseLoader,
    private val api: LinguaFlowApi,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : CourseRepository {

    override fun getCourses(
        learningLanguage: Language,
        fromLanguage: Language
    ): Flow<List<Course>> = flow {
        // Load from JSON first, filter by language
        val jsonCourses = courseLoader.loadAllCourses()
            .filter { it.language.code == learningLanguage.code }
            .map { it.toDomain() }
        emit(jsonCourses)
    }.flowOn(ioDispatcher)
    
    override fun getAllCourses(): Flow<List<Course>> = flow {
        // Load all courses from JSON
        val allCourses = courseLoader.loadAllCourses()
            .map { it.toDomain() }
        emit(allCourses)
    }.flowOn(ioDispatcher)

    override fun getCourseById(courseId: String): Flow<Course?> = flow {
        // Load from JSON file
        val course = courseLoader.loadCourse(courseId)?.toDomain()
        emit(course)
    }.flowOn(ioDispatcher)

    override fun getUnitsForCourse(courseId: String): Flow<List<LearningUnit>> = flow {
        val course = courseLoader.loadCourse(courseId)
        val units = course?.units?.map { it.toDomain(courseId) } ?: emptyList()
        emit(units)
    }.flowOn(ioDispatcher)

    override suspend fun downloadCourse(courseId: String): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            courseDao.updateDownloadStatus(courseId, true)
        }
    }

    override fun isCourseDownloaded(courseId: String): Flow<Boolean> {
        return courseDao.getCourseById(courseId)
            .map { it?.isDownloaded ?: false }
            .flowOn(ioDispatcher)
    }

    override suspend fun deleteDownloadedCourse(courseId: String): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            courseDao.updateDownloadStatus(courseId, false)
        }
    }

    override suspend fun syncCourses(): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            // Sync implementation would call API and update local DB
        }
    }

    override fun getRecommendedCourse(language: Language): Flow<Course?> = flow {
        val courses = courseLoader.loadAllCourses()
            .filter { it.language.code == language.code }
        emit(courses.firstOrNull()?.toDomain())
    }.flowOn(ioDispatcher)

    // ============================================
    // JSON to Domain Mapping Functions
    // ============================================
    
    private fun CourseJson.toDomain(): Course {
        return Course(
            id = courseId,
            language = Language.fromCode(language.code) ?: Language.ENGLISH,
            fromLanguage = Language.GERMAN, // Courses are from German
            title = title,
            description = description,
            imageUrl = null,
            units = units.map { it.toDomain(courseId) },
            totalLessons = units.sumOf { it.lessons.size },
            estimatedHours = estimatedHours.toFloat(),
            difficulty = CourseDifficulty.BEGINNER,
            isPremium = false
        )
    }
    
    private fun UnitJson.toDomain(courseId: String): LearningUnit {
        return LearningUnit(
            id = unitId,
            courseId = courseId,
            title = title,
            description = description,
            orderIndex = order,
            iconEmoji = "📚",
            lessons = lessons.map { it.toDomain(unitId) },
            isUnlocked = order == 0 || order == 1, // First two units unlocked
            completionPercentage = 0f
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
            "fillblank", "fill_blank" -> FillInBlankExercise(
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

    // Legacy mapping functions for Room entities (kept for compatibility)
    private fun CourseEntity.toDomain(units: List<LearningUnit>): Course {
        return Course(
            id = id,
            language = Language.fromCode(languageCode) ?: Language.ENGLISH,
            fromLanguage = Language.fromCode(fromLanguageCode) ?: Language.GERMAN,
            title = title,
            description = description,
            imageUrl = imageUrl,
            units = units,
            totalLessons = totalLessons,
            estimatedHours = estimatedHours,
            difficulty = CourseDifficulty.valueOf(difficulty),
            isPremium = isPremium
        )
    }

    private fun UnitEntity.toDomain(lessons: List<Lesson>): LearningUnit {
        return LearningUnit(
            id = id,
            courseId = courseId,
            title = title,
            description = description,
            orderIndex = orderIndex,
            iconEmoji = iconEmoji,
            lessons = lessons,
            isUnlocked = true,
            completionPercentage = 0f
        )
    }
}
