package com.linguaflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * Room entity for Streak Data.
 */
@Entity(tableName = "streak_data")
data class StreakDataEntity(
    @PrimaryKey
    val userId: String,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActivityDate: LocalDate? = null,
    val streakFreezeCount: Int = 0,
    val streakFreezeUsedToday: Boolean = false
)
