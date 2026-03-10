package com.linguaflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Room entity for daily progress tracking.
 */
@Entity(
    tableName = "daily_progress",
    primaryKeys = ["userId", "date"]
)
data class DailyProgressEntity(
    val userId: String,
    val date: LocalDate,
    val xpEarned: Int,
    val lessonsCompleted: Int,
    val minutesSpent: Int,
    val goalReached: Boolean,
    val languageCode: String
)

/**
 * Room entity for achievements.
 */
@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val achievementType: String,
    val title: String,
    val description: String,
    val iconUrl: String,
    val unlockedAt: LocalDateTime?,
    val progress: Float,
    val tier: String
)
