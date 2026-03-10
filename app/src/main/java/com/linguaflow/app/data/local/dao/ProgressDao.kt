package com.linguaflow.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.linguaflow.app.data.local.entity.AchievementEntity
import com.linguaflow.app.data.local.entity.DailyProgressEntity
import com.linguaflow.app.data.local.entity.StreakDataEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Data Access Object for Progress and Achievement operations.
 */
@Dao
interface ProgressDao {

    // Daily Progress
    @Query("SELECT * FROM daily_progress WHERE userId = :userId AND date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getDailyProgress(userId: String, startDate: LocalDate, endDate: LocalDate): Flow<List<DailyProgressEntity>>

    @Query("SELECT * FROM daily_progress WHERE userId = :userId AND date = :date")
    fun getTodayProgress(userId: String, date: LocalDate): Flow<DailyProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyProgress(progress: DailyProgressEntity)

    @Query("""
        UPDATE daily_progress SET 
            xpEarned = xpEarned + :xp,
            lessonsCompleted = lessonsCompleted + :lessons,
            minutesSpent = minutesSpent + :minutes
        WHERE userId = :userId AND date = :date
    """)
    suspend fun updateDailyProgress(userId: String, date: LocalDate, xp: Int, lessons: Int, minutes: Int)

    @Query("UPDATE daily_progress SET goalReached = 1 WHERE userId = :userId AND date = :date")
    suspend fun markGoalReached(userId: String, date: LocalDate)

    // Streak Data
    @Query("SELECT * FROM streak_data WHERE userId = :userId")
    fun getStreakData(userId: String): Flow<StreakDataEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStreakData(streak: StreakDataEntity)

    @Query("UPDATE streak_data SET currentStreak = currentStreak + 1, lastActivityDate = :date WHERE userId = :userId")
    suspend fun incrementStreak(userId: String, date: LocalDate)

    @Query("UPDATE streak_data SET currentStreak = 1, lastActivityDate = :date WHERE userId = :userId")
    suspend fun resetStreak(userId: String, date: LocalDate)

    @Query("UPDATE streak_data SET longestStreak = currentStreak WHERE userId = :userId AND currentStreak > longestStreak")
    suspend fun updateLongestStreak(userId: String)

    @Query("UPDATE streak_data SET streakFreezeUsedToday = 1 WHERE userId = :userId")
    suspend fun useStreakFreeze(userId: String)

    @Query("UPDATE streak_data SET streakFreezeUsedToday = 0 WHERE userId = :userId")
    suspend fun resetStreakFreezeUsage(userId: String)

    // Achievements
    @Query("SELECT * FROM achievements WHERE userId = :userId ORDER BY unlockedAt DESC")
    fun getAchievements(userId: String): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE userId = :userId AND unlockedAt IS NOT NULL ORDER BY unlockedAt DESC")
    fun getUnlockedAchievements(userId: String): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE userId = :userId AND achievementType = :type")
    fun getAchievementByType(userId: String, type: String): Flow<AchievementEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Query("UPDATE achievements SET progress = :progress WHERE userId = :userId AND achievementType = :type")
    suspend fun updateAchievementProgress(userId: String, type: String, progress: Float)

    @Query("UPDATE achievements SET unlockedAt = :unlockedAt WHERE userId = :userId AND achievementType = :type")
    suspend fun unlockAchievement(userId: String, type: String, unlockedAt: Long)

    // Statistics
    @Query("SELECT SUM(xpEarned) FROM daily_progress WHERE userId = :userId AND languageCode = :languageCode")
    fun getTotalXpForLanguage(userId: String, languageCode: String): Flow<Int?>

    @Query("SELECT SUM(minutesSpent) FROM daily_progress WHERE userId = :userId")
    fun getTotalMinutesSpent(userId: String): Flow<Int?>

    @Query("SELECT SUM(xpEarned) FROM daily_progress WHERE userId = :userId AND date >= :weekStart")
    fun getXpThisWeek(userId: String, weekStart: LocalDate): Flow<Int?>
}
