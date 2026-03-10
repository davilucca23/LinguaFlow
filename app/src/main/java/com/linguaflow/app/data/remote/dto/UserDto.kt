package com.linguaflow.app.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Data Transfer Object for User from API.
 */
@JsonClass(generateAdapter = true)
data class UserDto(
    @Json(name = "id") val id: String,
    @Json(name = "display_name") val displayName: String,
    @Json(name = "email") val email: String?,
    @Json(name = "avatar_url") val avatarUrl: String?,
    @Json(name = "native_language") val nativeLanguage: String,
    @Json(name = "learning_languages") val learningLanguages: List<LearningLanguageDto>,
    @Json(name = "total_xp") val totalXp: Int,
    @Json(name = "current_streak") val currentStreak: Int,
    @Json(name = "longest_streak") val longestStreak: Int,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "last_active_at") val lastActiveAt: String,
    @Json(name = "is_premium") val isPremium: Boolean
)

@JsonClass(generateAdapter = true)
data class LearningLanguageDto(
    @Json(name = "language") val language: String,
    @Json(name = "current_level") val currentLevel: String,
    @Json(name = "total_xp") val totalXp: Int,
    @Json(name = "started_at") val startedAt: String
)

/**
 * Data Transfer Object for Course from API.
 */
@JsonClass(generateAdapter = true)
data class CourseDto(
    @Json(name = "id") val id: String,
    @Json(name = "language") val language: String,
    @Json(name = "from_language") val fromLanguage: String,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "image_url") val imageUrl: String?,
    @Json(name = "units") val units: List<UnitDto>,
    @Json(name = "total_lessons") val totalLessons: Int,
    @Json(name = "estimated_hours") val estimatedHours: Float,
    @Json(name = "difficulty") val difficulty: String,
    @Json(name = "is_premium") val isPremium: Boolean
)

@JsonClass(generateAdapter = true)
data class UnitDto(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "order_index") val orderIndex: Int,
    @Json(name = "icon_emoji") val iconEmoji: String,
    @Json(name = "lessons") val lessons: List<LessonSummaryDto>
)

@JsonClass(generateAdapter = true)
data class LessonSummaryDto(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String,
    @Json(name = "order_index") val orderIndex: Int,
    @Json(name = "xp_reward") val xpReward: Int,
    @Json(name = "lesson_type") val lessonType: String
)
