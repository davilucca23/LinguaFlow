package com.linguaflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

/**
 * Room entity for User.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val displayName: String,
    val email: String?,
    val avatarUrl: String?,
    val nativeLanguageCode: String,
    val totalXp: Int,
    val lessonsCompleted: Int = 0,
    val currentStreak: Int,
    val longestStreak: Int,
    val createdAt: LocalDateTime,
    val lastActiveAt: LocalDateTime,
    val isPremium: Boolean,
    // Settings stored as JSON or individual columns
    val dailyGoalMinutes: Int,
    val notificationsEnabled: Boolean,
    val reminderTime: String?,
    val soundEnabled: Boolean,
    val hapticFeedbackEnabled: Boolean,
    val darkModePreference: String,
    val activeCourseId: String? = null
)

/**
 * Room entity for learning languages (many-to-one with User).
 */
@Entity(
    tableName = "learning_languages",
    primaryKeys = ["userId", "languageCode"]
)
data class LearningLanguageEntity(
    val userId: String,
    val languageCode: String,
    val currentLevelCode: String,
    val totalXp: Int,
    val startedAt: LocalDateTime
)
