package com.linguaflow.app.domain.repository

import com.linguaflow.app.domain.model.Exercise
import com.linguaflow.app.domain.model.Lesson
import com.linguaflow.app.domain.model.LessonCompletionState
import com.linguaflow.app.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for lesson-related operations.
 */
interface LessonRepository {

    /**
     * Get lessons for a unit.
     */
    fun getLessonsForUnit(unitId: String): Flow<List<Lesson>>

    /**
     * Get a specific lesson by ID with exercises.
     */
    fun getLessonById(lessonId: String): Flow<Lesson?>

    /**
     * Get exercises for a lesson.
     */
    fun getExercisesForLesson(lessonId: String): Flow<List<Exercise>>

    /**
     * Get the next recommended lesson for user.
     */
    fun getNextLesson(): Flow<Lesson?>

    /**
     * Get lessons due for review (based on SRS).
     */
    fun getReviewLessons(): Flow<List<Lesson>>

    /**
     * Start a lesson session.
     */
    suspend fun startLesson(lessonId: String): Result<Unit>

    /**
     * Submit an exercise answer.
     */
    suspend fun submitAnswer(
        lessonId: String,
        exerciseId: String,
        answer: String,
        isCorrect: Boolean,
        timeSpentSeconds: Int
    ): Result<Unit>

    /**
     * Complete a lesson.
     */
    suspend fun completeLesson(
        lessonId: String,
        score: Float,
        xpEarned: Int,
        perfectScore: Boolean
    ): Result<LessonCompletionState.Completed>

    /**
     * Get lesson completion state.
     */
    fun getLessonProgress(lessonId: String): Flow<LessonCompletionState>

    /**
     * Reset lesson progress.
     */
    suspend fun resetLessonProgress(lessonId: String): Result<Unit>
}
