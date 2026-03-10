package com.linguaflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for Lesson.
 */
@Entity(
    tableName = "lessons",
    foreignKeys = [
        ForeignKey(
            entity = UnitEntity::class,
            parentColumns = ["id"],
            childColumns = ["unitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("unitId")]
)
data class LessonEntity(
    @PrimaryKey
    val id: String,
    val unitId: String,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val xpReward: Int,
    val estimatedDurationMinutes: Int,
    val lessonType: String,
    val requiredCorrectAnswers: Int
)

/**
 * Room entity for Exercise.
 */
@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("lessonId")]
)
data class ExerciseEntity(
    @PrimaryKey
    val id: String,
    val lessonId: String,
    val orderIndex: Int,
    val exerciseType: String, // MULTIPLE_CHOICE, FILL_IN_BLANK, etc.
    val instructions: String,
    val xpValue: Int,
    val difficulty: String,
    // JSON-encoded exercise-specific data
    val dataJson: String
)

/**
 * Room entity for tracking lesson progress.
 */
@Entity(
    tableName = "lesson_progress",
    primaryKeys = ["lessonId", "userId"]
)
data class LessonProgressEntity(
    val lessonId: String,
    val userId: String,
    val status: String, // NOT_STARTED, IN_PROGRESS, COMPLETED
    val currentExerciseIndex: Int,
    val correctAnswers: Int,
    val totalAnswered: Int,
    val score: Float?,
    val xpEarned: Int?,
    val perfectScore: Boolean,
    val completedAt: Long?
)
