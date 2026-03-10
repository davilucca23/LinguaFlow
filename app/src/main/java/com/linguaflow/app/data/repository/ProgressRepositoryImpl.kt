package com.linguaflow.app.data.repository

import com.linguaflow.app.data.local.dao.ProgressDao
import com.linguaflow.app.data.local.entity.AchievementEntity
import com.linguaflow.app.data.local.entity.DailyProgressEntity
import com.linguaflow.app.data.local.entity.StreakDataEntity
import com.linguaflow.app.di.IoDispatcher
import com.linguaflow.app.domain.model.Achievement
import com.linguaflow.app.domain.model.AchievementTier
import com.linguaflow.app.domain.model.AchievementType
import com.linguaflow.app.domain.model.DailyProgress
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.LanguageLevel
import com.linguaflow.app.domain.model.Progress
import com.linguaflow.app.domain.model.StreakData
import com.linguaflow.app.domain.model.WeeklyGoalProgress
import com.linguaflow.app.domain.repository.LeaderboardEntry
import com.linguaflow.app.domain.repository.LeaderboardPosition
import com.linguaflow.app.domain.repository.ProgressRepository
import com.linguaflow.app.domain.repository.XpResult
import com.linguaflow.app.domain.repository.XpSource
import com.linguaflow.app.util.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressRepositoryImpl @Inject constructor(
    private val progressDao: ProgressDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ProgressRepository {

    private val userId = "default_user"

    override fun getProgress(language: Language): Flow<Progress> {
        val today = LocalDate.now()
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        
        return progressDao.getDailyProgress(userId, weekStart, today)
            .map { dailyList ->
                val totalXp = dailyList.sumOf { it.xpEarned }
                Progress(
                    userId = userId,
                    language = language,
                    totalXp = totalXp,
                    currentLevel = LanguageLevel.fromXp(totalXp),
                    lessonsCompleted = dailyList.sumOf { it.lessonsCompleted },
                    vocabularyLearned = 0,
                    perfectLessons = 0,
                    totalTimeSpentMinutes = dailyList.sumOf { it.minutesSpent },
                    streakData = StreakData(
                        currentStreak = 0,
                        longestStreak = 0,
                        lastActivityDate = today,
                        streakFreezeAvailable = false,
                        streakFreezeUsedToday = false
                    ),
                    dailyProgress = dailyList.map { it.toDomain() },
                    weeklyGoalProgress = WeeklyGoalProgress(
                        weekStartDate = weekStart,
                        targetXp = 500,
                        earnedXp = totalXp,
                        daysCompleted = dailyList.count { it.goalReached },
                        daysRemaining = 7 - dailyList.size
                    ),
                    achievements = emptyList()
                )
            }
            .flowOn(ioDispatcher)
    }

    override fun getStreakData(): Flow<StreakData> {
        return progressDao.getStreakData(userId)
            .map { entity ->
                entity?.toDomain() ?: StreakData(
                    currentStreak = 0,
                    longestStreak = 0,
                    lastActivityDate = LocalDate.now(),
                    streakFreezeAvailable = false,
                    streakFreezeUsedToday = false
                )
            }
            .flowOn(ioDispatcher)
    }

    override fun getDailyProgress(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<DailyProgress>> {
        return progressDao.getDailyProgress(userId, startDate, endDate)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override fun getTodayProgress(): Flow<DailyProgress> {
        return progressDao.getTodayProgress(userId, LocalDate.now())
            .map { entity ->
                entity?.toDomain() ?: DailyProgress(
                    date = LocalDate.now(),
                    xpEarned = 0,
                    lessonsCompleted = 0,
                    minutesSpent = 0,
                    goalReached = false
                )
            }
            .flowOn(ioDispatcher)
    }

    override suspend fun addXp(
        language: Language,
        xp: Int,
        source: XpSource
    ): Result<XpResult> = withContext(ioDispatcher) {
        Result.runCatching {
            val today = LocalDate.now()
            
            // Ensure daily progress exists
            val existing = progressDao.getTodayProgress(userId, today)
            
            progressDao.updateDailyProgress(userId, today, xp, 0, 0)
            
            XpResult(
                xpAdded = xp,
                totalXp = xp, // Would be calculated from DB
                leveledUp = false,
                newLevel = null,
                streakBonusApplied = false,
                newAchievements = emptyList()
            )
        }
    }

    override suspend fun recordActivity(
        language: Language,
        minutesSpent: Int,
        lessonsCompleted: Int
    ): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            val today = LocalDate.now()
            progressDao.updateDailyProgress(userId, today, 0, lessonsCompleted, minutesSpent)
            
            // Update streak
            updateStreak()
        }
    }

    private suspend fun updateStreak() {
        val today = LocalDate.now()
        val streakData = progressDao.getStreakData(userId)
        
        // Streak logic would go here
        progressDao.incrementStreak(userId, today)
        progressDao.updateLongestStreak(userId)
    }

    override suspend fun useStreakFreeze(): Result<Boolean> = withContext(ioDispatcher) {
        Result.runCatching {
            progressDao.useStreakFreeze(userId)
            true
        }
    }

    override fun getAchievements(): Flow<List<Achievement>> {
        return progressDao.getAchievements(userId)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override fun getUnlockedAchievements(): Flow<List<Achievement>> {
        return progressDao.getUnlockedAchievements(userId)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override suspend fun checkAchievements(): Result<List<Achievement>> = withContext(ioDispatcher) {
        Result.runCatching {
            // Achievement checking logic
            emptyList<Achievement>()
        }
    }

    override fun getLeaderboardPosition(): Flow<LeaderboardPosition> {
        val weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return progressDao.getXpThisWeek(userId, weekStart)
            .map { xp ->
                LeaderboardPosition(
                    rank = 1,
                    totalUsers = 1,
                    percentile = 100f,
                    xpThisWeek = xp ?: 0
                )
            }
            .flowOn(ioDispatcher)
    }

    override fun getWeeklyLeaderboard(): Flow<List<LeaderboardEntry>> {
        // Would fetch from API
        return progressDao.getAchievements(userId)
            .map { emptyList<LeaderboardEntry>() }
            .flowOn(ioDispatcher)
    }

    // Mapping functions
    private fun DailyProgressEntity.toDomain(): DailyProgress {
        return DailyProgress(
            date = date,
            xpEarned = xpEarned,
            lessonsCompleted = lessonsCompleted,
            minutesSpent = minutesSpent,
            goalReached = goalReached
        )
    }

    private fun StreakDataEntity.toDomain(): StreakData {
        return StreakData(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            lastActivityDate = lastActivityDate ?: LocalDate.now(),
            streakFreezeAvailable = streakFreezeCount > 0,
            streakFreezeUsedToday = streakFreezeUsedToday
        )
    }

    private fun AchievementEntity.toDomain(): Achievement {
        return Achievement(
            id = id,
            type = AchievementType.valueOf(achievementType),
            title = title,
            description = description,
            iconUrl = iconUrl,
            unlockedAt = unlockedAt,
            progress = progress,
            tier = AchievementTier.valueOf(tier)
        )
    }
}
