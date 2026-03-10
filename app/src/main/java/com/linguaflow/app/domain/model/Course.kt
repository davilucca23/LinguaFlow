package com.linguaflow.app.domain.model

/**
 * Domain model representing a language course.
 * A course contains multiple units, each with multiple lessons.
 */
data class Course(
    val id: String,
    val language: Language,
    val fromLanguage: Language,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val units: List<LearningUnit>,
    val totalLessons: Int,
    val estimatedHours: Float,
    val difficulty: CourseDifficulty,
    val isPremium: Boolean
)

/**
 * A unit within a course (e.g., "Basics 1", "Greetings").
 */
data class LearningUnit(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val iconEmoji: String,
    val lessons: List<Lesson>,
    val isUnlocked: Boolean,
    val completionPercentage: Float
)

/**
 * Difficulty levels for courses.
 */
enum class CourseDifficulty(val displayName: String) {
    BEGINNER("Beginner"),
    ELEMENTARY("Elementary"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}
