package com.linguaflow.app.domain.repository

import com.linguaflow.app.domain.model.Achievement
import com.linguaflow.app.domain.model.DailyProgress
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.Progress
import com.linguaflow.app.domain.model.StreakData
import com.linguaflow.app.util.Result
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface for progress and gamification operations.
 */
interface ProgressRepository {

    /**
     * Get overall progress for a language.
     */
    fun getProgress(language: Language): Flow<Progress>

    /**
     * Get streak data.
     */
    fun getStreakData(): Flow<StreakData>

    /**
     * Get daily progress for date range.
     */
    fun getDailyProgress(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<DailyProgress>>

    /**
     * Get today's progress.
     */
    fun getTodayProgress(): Flow<DailyProgress>

    /**
     * Add XP to user's progress.
     */
    suspend fun addXp(
        language: Language,
        xp: Int,
        source: XpSource
    ): Result<XpResult>

    /**
     * Record learning activity.
     */
    suspend fun recordActivity(
        language: Language,
        minutesSpent: Int,
        lessonsCompleted: Int
    ): Result<Unit>

    /**
     * Use a streak freeze.
     */
    suspend fun useStreakFreeze(): Result<Boolean>

    /**
     * Get all achievements.
     */
    fun getAchievements(): Flow<List<Achievement>>

    /**
     * Get unlocked achievements.
     */
    fun getUnlockedAchievements(): Flow<List<Achievement>>

    /**
     * Check and unlock new achievements.
     */
    suspend fun checkAchievements(): Result<List<Achievement>>

    /**
     * Get leaderboard position.
     */
    fun getLeaderboardPosition(): Flow<LeaderboardPosition>

    /**
     * Get weekly leaderboard.
     */
    fun getWeeklyLeaderboard(): Flow<List<LeaderboardEntry>>
}

/**
 * Source of XP earned.
 */
enum class XpSource {
    LESSON,
    REVIEW,
    VOCABULARY,
    STREAK_BONUS,
    ACHIEVEMENT,
    CHALLENGE,
    DAILY_GOAL
}

/**
 * Result of adding XP.
 */
data class XpResult(
    val xpAdded: Int,
    val totalXp: Int,
    val leveledUp: Boolean,
    val newLevel: Int?,
    val streakBonusApplied: Boolean,
    val newAchievements: List<Achievement>
)

/**
 * User's position on leaderboard.
 */
data class LeaderboardPosition(
    val rank: Int,
    val totalUsers: Int,
    val percentile: Float,
    val xpThisWeek: Int
)

/**
 * Entry in the leaderboard.
 */
data class LeaderboardEntry(
    val userId: String,
    val displayName: String,
    val avatarUrl: String?,
    val rank: Int,
    val xpThisWeek: Int,
    val isCurrentUser: Boolean
)
