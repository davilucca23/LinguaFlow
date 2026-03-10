package com.linguaflow.app.presentation.ui.screens.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.linguaflow.app.domain.model.Course
import com.linguaflow.app.domain.model.CourseDifficulty
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.LearningUnit
import com.linguaflow.app.domain.model.Lesson
import com.linguaflow.app.domain.model.LessonCompletionState
import com.linguaflow.app.domain.model.LessonType
import com.linguaflow.app.domain.repository.CourseRepository
import com.linguaflow.app.domain.repository.LessonRepository
import com.linguaflow.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import javax.inject.Inject

/**
 * ViewModel for the Learn screen showing course units and lessons.
 */
@HiltViewModel
class LearnViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val courseRepository: CourseRepository,
    private val lessonRepository: LessonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LearnUiState())
    val uiState: StateFlow<LearnUiState> = _uiState.asStateFlow()

    init {
        loadCourseData()
    }

    private fun loadCourseData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                userRepository.getCurrentUser().collectLatest { user ->
                    if (user != null && user.activeCourseId != null) {
                        courseRepository.getCourseById(user.activeCourseId!!)
                            .catch { e ->
                                // On error, load demo data
                                loadDemoData()
                            }
                            .collectLatest { course ->
                                if (course != null) {
                                    // Load progress for all lessons in the course
                                    val progressMap = loadLessonProgress(course)
                                    _uiState.update { 
                                        it.copy(
                                            course = course,
                                            units = course.units,
                                            lessonProgress = progressMap,
                                            isLoading = false
                                        )
                                    }
                                } else {
                                    loadDemoData()
                                }
                            }
                    } else {
                        // No user or no active course - load demo data
                        loadDemoData()
                    }
                }
            } catch (e: Exception) {
                loadDemoData()
            }
        }
    }
    
    private suspend fun loadLessonProgress(course: Course): Map<String, Float> {
        val progressMap = mutableMapOf<String, Float>()
        course.units.forEach { unit ->
            unit.lessons.forEach { lesson ->
                try {
                    val state = lessonRepository.getLessonProgress(lesson.id).first()
                    progressMap[lesson.id] = when (state) {
                        is LessonCompletionState.Completed -> 1f
                        is LessonCompletionState.InProgress -> {
                            if (lesson.exercises.isNotEmpty()) {
                                state.totalAnswered.toFloat() / lesson.exercises.size
                            } else {
                                0.5f
                            }
                        }
                        else -> 0f
                    }
                } catch (e: Exception) {
                    progressMap[lesson.id] = 0f
                }
            }
        }
        return progressMap
    }

    private fun loadDemoData() {
        val demoCourse = createDemoCourse()
        _uiState.update { 
            it.copy(
                course = demoCourse,
                units = demoCourse.units,
                isLoading = false,
                lessonProgress = mapOf(
                    "lesson_1_1" to 1f,     // Completed
                    "lesson_1_2" to 0.6f,   // In progress
                    "lesson_1_3" to 0f      // Not started
                )
            )
        }
    }

    private fun createDemoCourse(): Course {
        return Course(
            id = "demo_english",
            language = Language.ENGLISH,
            fromLanguage = Language.GERMAN,
            title = "Englisch für Anfänger",
            description = "Lerne Englisch von Grund auf",
            imageUrl = null,
            totalLessons = 10,
            estimatedHours = 5f,
            difficulty = CourseDifficulty.BEGINNER,
            isPremium = false,
            units = listOf(
                LearningUnit(
                    id = "unit_1",
                    courseId = "demo_english",
                    title = "Grundlagen",
                    description = "Begrüßungen und einfache Ausdrücke",
                    orderIndex = 0,
                    iconEmoji = "👋",
                    isUnlocked = true,
                    completionPercentage = 0.5f,
                    lessons = listOf(
                        Lesson(
                            id = "lesson_1_1",
                            unitId = "unit_1",
                            title = "Hallo & Tschüss",
                            description = "Lerne grundlegende Begrüßungen",
                            orderIndex = 0,
                            exercises = emptyList(),
                            xpReward = 10,
                            estimatedDuration = Duration.ofMinutes(5),
                            lessonType = LessonType.VOCABULARY,
                            requiredCorrectAnswers = 5,
                            isUnlocked = true,
                            completionState = LessonCompletionState.Completed(
                                score = 1f,
                                xpEarned = 10,
                                perfectScore = true,
                                completedAt = System.currentTimeMillis()
                            )
                        ),
                        Lesson(
                            id = "lesson_1_2",
                            unitId = "unit_1",
                            title = "Wie geht's?",
                            description = "Frage nach dem Befinden",
                            orderIndex = 1,
                            exercises = emptyList(),
                            xpReward = 10,
                            estimatedDuration = Duration.ofMinutes(5),
                            lessonType = LessonType.VOCABULARY,
                            requiredCorrectAnswers = 5,
                            isUnlocked = true,
                            completionState = LessonCompletionState.InProgress(
                                currentExerciseIndex = 3,
                                correctAnswers = 2,
                                totalAnswered = 3
                            )
                        ),
                        Lesson(
                            id = "lesson_1_3",
                            unitId = "unit_1",
                            title = "Sich vorstellen",
                            description = "Name und Herkunft angeben",
                            orderIndex = 2,
                            exercises = emptyList(),
                            xpReward = 15,
                            estimatedDuration = Duration.ofMinutes(8),
                            lessonType = LessonType.GRAMMAR,
                            requiredCorrectAnswers = 6,
                            isUnlocked = false,
                            completionState = LessonCompletionState.NotStarted
                        ),
                        Lesson(
                            id = "lesson_1_4",
                            unitId = "unit_1",
                            title = "Zahlen 1-10",
                            description = "Die ersten Zahlen lernen",
                            orderIndex = 3,
                            exercises = emptyList(),
                            xpReward = 10,
                            estimatedDuration = Duration.ofMinutes(5),
                            lessonType = LessonType.VOCABULARY,
                            requiredCorrectAnswers = 5,
                            isUnlocked = false,
                            completionState = LessonCompletionState.NotStarted
                        )
                    )
                ),
                LearningUnit(
                    id = "unit_2",
                    courseId = "demo_english",
                    title = "Familie & Freunde",
                    description = "Familienmitglieder und Beziehungen",
                    orderIndex = 1,
                    iconEmoji = "👨‍👩‍👧‍👦",
                    isUnlocked = false,
                    completionPercentage = 0f,
                    lessons = listOf(
                        Lesson(
                            id = "lesson_2_1",
                            unitId = "unit_2",
                            title = "Die Familie",
                            description = "Eltern, Geschwister, Großeltern",
                            orderIndex = 0,
                            exercises = emptyList(),
                            xpReward = 10,
                            estimatedDuration = Duration.ofMinutes(6),
                            lessonType = LessonType.VOCABULARY,
                            requiredCorrectAnswers = 5,
                            isUnlocked = false,
                            completionState = LessonCompletionState.NotStarted
                        ),
                        Lesson(
                            id = "lesson_2_2",
                            unitId = "unit_2",
                            title = "Mein Freund",
                            description = "Über Freundschaft sprechen",
                            orderIndex = 1,
                            exercises = emptyList(),
                            xpReward = 15,
                            estimatedDuration = Duration.ofMinutes(8),
                            lessonType = LessonType.CONVERSATION,
                            requiredCorrectAnswers = 6,
                            isUnlocked = false,
                            completionState = LessonCompletionState.NotStarted
                        ),
                        Lesson(
                            id = "lesson_2_3",
                            unitId = "unit_2",
                            title = "Possessivpronomen",
                            description = "Mein, dein, sein, ihr...",
                            orderIndex = 2,
                            exercises = emptyList(),
                            xpReward = 20,
                            estimatedDuration = Duration.ofMinutes(10),
                            lessonType = LessonType.GRAMMAR,
                            requiredCorrectAnswers = 7,
                            isUnlocked = false,
                            completionState = LessonCompletionState.NotStarted
                        )
                    )
                ),
                LearningUnit(
                    id = "unit_3",
                    courseId = "demo_english",
                    title = "Essen & Trinken",
                    description = "Lebensmittel und im Restaurant",
                    orderIndex = 2,
                    iconEmoji = "🍕",
                    isUnlocked = false,
                    completionPercentage = 0f,
                    lessons = listOf(
                        Lesson(
                            id = "lesson_3_1",
                            unitId = "unit_3",
                            title = "Frühstück",
                            description = "Was isst du zum Frühstück?",
                            orderIndex = 0,
                            exercises = emptyList(),
                            xpReward = 10,
                            estimatedDuration = Duration.ofMinutes(5),
                            lessonType = LessonType.VOCABULARY,
                            requiredCorrectAnswers = 5,
                            isUnlocked = false,
                            completionState = LessonCompletionState.NotStarted
                        ),
                        Lesson(
                            id = "lesson_3_2",
                            unitId = "unit_3",
                            title = "Im Restaurant",
                            description = "Bestellen und bezahlen",
                            orderIndex = 1,
                            exercises = emptyList(),
                            xpReward = 20,
                            estimatedDuration = Duration.ofMinutes(10),
                            lessonType = LessonType.CONVERSATION,
                            requiredCorrectAnswers = 7,
                            isUnlocked = false,
                            completionState = LessonCompletionState.NotStarted
                        ),
                        Lesson(
                            id = "lesson_3_3",
                            unitId = "unit_3",
                            title = "Ich möchte...",
                            description = "Wünsche ausdrücken",
                            orderIndex = 2,
                            exercises = emptyList(),
                            xpReward = 15,
                            estimatedDuration = Duration.ofMinutes(8),
                            lessonType = LessonType.GRAMMAR,
                            requiredCorrectAnswers = 6,
                            isUnlocked = false,
                            completionState = LessonCompletionState.NotStarted
                        )
                    )
                )
            )
        )
    }

    private fun loadAvailableCourses(nativeLanguage: Language, learningLanguage: Language) {
        viewModelScope.launch {
            courseRepository.getCourses(learningLanguage, nativeLanguage)
                .catch { e ->
                    loadDemoData()
                }
                .collectLatest { courses ->
                    if (courses.isEmpty()) {
                        loadDemoData()
                    } else {
                        _uiState.update { 
                            it.copy(
                                availableCourses = courses,
                                isLoading = false
                            )
                        }
                    }
                }
        }
    }

    fun selectCourse(courseId: String) {
        viewModelScope.launch {
            userRepository.setActiveCourse(courseId)
            loadCourseData()
        }
    }

    fun refresh() {
        loadCourseData()
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

/**
 * UI state for the Learn screen.
 */
data class LearnUiState(
    val course: Course? = null,
    val units: List<LearningUnit> = emptyList(),
    val lessonProgress: Map<String, Float> = emptyMap(),
    val availableCourses: List<Course> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    fun isLessonCompleted(lessonId: String): Boolean {
        return (lessonProgress[lessonId] ?: 0f) >= 1f
    }

    fun getLessonProgress(lessonId: String): Float {
        return lessonProgress[lessonId] ?: 0f
    }

    fun isLessonLocked(lesson: Lesson, unitLessons: List<Lesson>): Boolean {
        val lessonIndex = unitLessons.indexOf(lesson)
        if (lessonIndex <= 0) return false
        
        // Check if previous lesson is completed
        val previousLesson = unitLessons[lessonIndex - 1]
        return !isLessonCompleted(previousLesson.id)
    }
}
