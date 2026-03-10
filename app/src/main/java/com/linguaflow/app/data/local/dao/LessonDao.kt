package com.linguaflow.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.linguaflow.app.data.local.entity.ExerciseEntity
import com.linguaflow.app.data.local.entity.LessonEntity
import com.linguaflow.app.data.local.entity.LessonProgressEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Lesson operations.
 */
@Dao
interface LessonDao {

    @Query("SELECT * FROM lessons WHERE unitId = :unitId ORDER BY orderIndex ASC")
    fun getLessonsForUnit(unitId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId")
    fun getLessonById(lessonId: String): Flow<LessonEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(lesson: LessonEntity)

    @Query("DELETE FROM lessons WHERE unitId = :unitId")
    suspend fun deleteLessonsForUnit(unitId: String)

    // Exercises
    @Query("SELECT * FROM exercises WHERE lessonId = :lessonId ORDER BY orderIndex ASC")
    fun getExercisesForLesson(lessonId: String): Flow<List<ExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Query("DELETE FROM exercises WHERE lessonId = :lessonId")
    suspend fun deleteExercisesForLesson(lessonId: String)

    // Progress
    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId AND userId = :userId")
    fun getLessonProgress(lessonId: String, userId: String): Flow<LessonProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("UPDATE lesson_progress SET currentExerciseIndex = :index, correctAnswers = :correct, totalAnswered = :total WHERE lessonId = :lessonId AND userId = :userId")
    suspend fun updateProgress(lessonId: String, userId: String, index: Int, correct: Int, total: Int)

    @Query("UPDATE lesson_progress SET status = 'COMPLETED', score = :score, xpEarned = :xp, perfectScore = :perfect, completedAt = :completedAt WHERE lessonId = :lessonId AND userId = :userId")
    suspend fun completeLesson(lessonId: String, userId: String, score: Float, xp: Int, perfect: Boolean, completedAt: Long)

    @Query("DELETE FROM lesson_progress WHERE lessonId = :lessonId AND userId = :userId")
    suspend fun resetProgress(lessonId: String, userId: String)

    // Get next incomplete lesson
    @Query("""
        SELECT l.* FROM lessons l
        LEFT JOIN lesson_progress lp ON l.id = lp.lessonId AND lp.userId = :userId
        WHERE lp.status IS NULL OR lp.status != 'COMPLETED'
        ORDER BY l.orderIndex ASC
        LIMIT 1
    """)
    fun getNextIncompleteLesson(userId: String): Flow<LessonEntity?>

    // Count completed lessons
    @Query("SELECT COUNT(*) FROM lesson_progress WHERE userId = :userId AND status = 'COMPLETED'")
    fun getCompletedLessonsCount(userId: String): Flow<Int>

    @Transaction
    suspend fun insertLessonWithExercises(lesson: LessonEntity, exercises: List<ExerciseEntity>) {
        insertLesson(lesson)
        insertExercises(exercises)
    }
}
