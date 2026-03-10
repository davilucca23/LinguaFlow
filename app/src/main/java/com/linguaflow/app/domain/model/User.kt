package com.linguaflow.app.domain.model

import java.time.LocalDateTime

/**
 * Domain model representing a user in the app.
 */
data class User(
    val id: String,
    val displayName: String,
    val email: String?,
    val avatarUrl: String?,
    val nativeLanguage: Language,
    val learningLanguages: List<LearningLanguage>,
    val activeCourseId: String?,
    val totalXp: Int,
    val lessonsCompleted: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val createdAt: LocalDateTime,
    val lastActiveAt: LocalDateTime,
    val isPremium: Boolean,
    val settings: UserSettings
)

/**
 * Represents a language the user is learning with their progress.
 */
data class LearningLanguage(
    val language: Language,
    val currentLevel: LanguageLevel,
    val totalXp: Int,
    val startedAt: LocalDateTime
)

/**
 * User preferences and settings.
 */
data class UserSettings(
    val dailyGoalMinutes: Int,
    val notificationsEnabled: Boolean,
    val reminderTime: String?, // HH:mm format
    val soundEnabled: Boolean,
    val hapticFeedbackEnabled: Boolean,
    val darkModePreference: DarkModePreference
)

enum class DarkModePreference {
    SYSTEM,
    LIGHT,
    DARK
}
