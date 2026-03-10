package com.linguaflow.app.presentation.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.linguaflow.app.domain.model.Course
import com.linguaflow.app.domain.model.DailyProgress
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.Lesson
import com.linguaflow.app.domain.model.LessonCompletionState
import com.linguaflow.app.domain.model.StreakData
import com.linguaflow.app.domain.model.User
import com.linguaflow.app.domain.repository.CourseRepository
import com.linguaflow.app.domain.repository.ProgressRepository
import com.linguaflow.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Home/Dashboard screen.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val courseRepository: CourseRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Load user data
            userRepository.getCurrentUser()
                .catch { e ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Fehler beim Laden"
                        ) 
                    }
                }
                .collectLatest { user ->
                    _uiState.update { 
                        it.copy(
                            user = user,
                            isLoading = false
                        ) 
                    }
                    // Load enrolled courses for switching
                    loadEnrolledCourses()
                    // Load active course if user has one
                    user?.activeCourseId?.let { courseId ->
                        loadActiveCourse(courseId)
                    }
                }
        }

        viewModelScope.launch {
            // Load streak data
            progressRepository.getStreakData()
                .catch { /* Ignore errors for streak */ }
                .collect { streakData ->
                    _uiState.update { it.copy(streakData = streakData) }
                }
        }

        viewModelScope.launch {
            // Load today's progress
            progressRepository.getTodayProgress()
                .catch { /* Ignore errors */ }
                .collect { progress ->
                    _uiState.update { it.copy(todayProgress = progress) }
                }
        }
    }

    private fun loadActiveCourse(courseId: String) {
        viewModelScope.launch {
            courseRepository.getCourseById(courseId)
                .catch { /* Ignore errors */ }
                .collectLatest { course ->
                    if (course != null) {
                        _uiState.update { it.copy(activeCourse = course) }
                        // Get the first uncompleted lesson as next lesson
                        val nextLesson = course.units
                            .flatMap { it.lessons }
                            .firstOrNull { it.completionState !is LessonCompletionState.Completed }
                        _uiState.update { it.copy(nextLesson = nextLesson) }
                    }
                }
        }
    }
    
    private fun loadEnrolledCourses() {
        viewModelScope.launch {
            try {
                // Get user's learning languages
                val userLanguages = _uiState.value.user?.learningLanguages
                    ?.map { it.language.code }
                    ?.toSet()
                    ?: emptySet()
                
                if (userLanguages.isEmpty()) {
                    _uiState.update { it.copy(enrolledCourses = emptyList()) }
                    return@launch
                }
                
                // Load only courses for languages user is learning
                courseRepository.getAllCourses()
                    .catch { /* Ignore errors */ }
                    .collectLatest { courses ->
                        val enrolledCourses = courses.filter { course ->
                            course.language.code in userLanguages
                        }
                        _uiState.update { it.copy(enrolledCourses = enrolledCourses) }
                    }
            } catch (e: Exception) {
                // Ignore errors
            }
        }
    }
    
    fun toggleCourseSwitcher() {
        _uiState.update { it.copy(showCourseSwitcher = !it.showCourseSwitcher) }
    }
    
    fun switchCourse(courseId: String) {
        viewModelScope.launch {
            userRepository.setActiveCourse(courseId)
            _uiState.update { it.copy(showCourseSwitcher = false) }
            loadDashboardData()
        }
    }

    fun refresh() {
        loadDashboardData()
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

/**
 * UI state for the Home screen.
 */
data class HomeUiState(
    val user: User? = null,
    val streakData: StreakData? = null,
    val todayProgress: DailyProgress? = null,
    val activeCourse: Course? = null,
    val nextLesson: Lesson? = null,
    val enrolledCourses: List<Course> = emptyList(),
    val showCourseSwitcher: Boolean = false,
    val recommendedLessons: List<Lesson> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val displayName: String
        get() = user?.displayName ?: "Lerner"
    
    val currentStreak: Int
        get() = streakData?.currentStreak ?: 0
    
    val todayXp: Int
        get() = todayProgress?.xpEarned ?: 0
    
    val dailyGoalProgress: Float
        get() {
            val goal = user?.settings?.dailyGoalMinutes ?: 10
            val completed = todayProgress?.minutesSpent ?: 0
            return (completed.toFloat() / goal).coerceIn(0f, 1f)
        }
    
    val dailyGoalMinutes: Int
        get() = user?.settings?.dailyGoalMinutes ?: 10
    
    val minutesLearned: Int
        get() = todayProgress?.minutesSpent ?: 0
    
    val targetLanguage: Language?
        get() = user?.learningLanguages?.firstOrNull()?.language
    
    val hasCompletedTodaysGoal: Boolean
        get() = dailyGoalProgress >= 1f
}
