package com.linguaflow.app.domain.repository

import com.linguaflow.app.domain.model.Course
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.LearningUnit
import com.linguaflow.app.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for course-related operations.
 */
interface CourseRepository {

    /**
     * Get all available courses for a language pair.
     */
    fun getCourses(
        learningLanguage: Language,
        fromLanguage: Language
    ): Flow<List<Course>>
    
    /**
     * Get all available courses (for course switching).
     */
    fun getAllCourses(): Flow<List<Course>>

    /**
     * Get a specific course by ID.
     */
    fun getCourseById(courseId: String): Flow<Course?>

    /**
     * Get units for a course with progress information.
     */
    fun getUnitsForCourse(courseId: String): Flow<List<LearningUnit>>

    /**
     * Download course for offline use.
     */
    suspend fun downloadCourse(courseId: String): Result<Unit>

    /**
     * Check if course is available offline.
     */
    fun isCourseDownloaded(courseId: String): Flow<Boolean>

    /**
     * Delete downloaded course data.
     */
    suspend fun deleteDownloadedCourse(courseId: String): Result<Unit>

    /**
     * Sync courses from remote.
     */
    suspend fun syncCourses(): Result<Unit>

    /**
     * Get recommended course for user.
     */
    fun getRecommendedCourse(language: Language): Flow<Course?>
}
