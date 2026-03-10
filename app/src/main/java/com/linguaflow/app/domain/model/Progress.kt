package com.linguaflow.app.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * User's learning progress and statistics.
 */
data class Progress(
    val userId: String,
    val language: Language,
    val totalXp: Int,
    val currentLevel: LanguageLevel,
    val lessonsCompleted: Int,
    val vocabularyLearned: Int,
    val perfectLessons: Int,
    val totalTimeSpentMinutes: Int,
    val streakData: StreakData,
    val dailyProgress: List<DailyProgress>,
    val weeklyGoalProgress: WeeklyGoalProgress,
    val achievements: List<Achievement>
)

/**
 * Streak tracking data.
 */
data class StreakData(
    val currentStreak: Int,
    val longestStreak: Int,
    val lastActivityDate: LocalDate,
    val streakFreezeAvailable: Boolean,
    val streakFreezeUsedToday: Boolean
)

/**
 * Progress for a single day.
 */
data class DailyProgress(
    val date: LocalDate,
    val xpEarned: Int,
    val lessonsCompleted: Int,
    val minutesSpent: Int,
    val goalReached: Boolean
)

/**
 * Weekly learning goal progress.
 */
data class WeeklyGoalProgress(
    val weekStartDate: LocalDate,
    val targetXp: Int,
    val earnedXp: Int,
    val daysCompleted: Int,
    val daysRemaining: Int
) {
    val progressPercentage: Float
        get() = (earnedXp.toFloat() / targetXp).coerceIn(0f, 1f)
}

/**
 * Achievement/badge earned by user.
 */
data class Achievement(
    val id: String,
    val type: AchievementType,
    val title: String,
    val description: String,
    val iconUrl: String,
    val unlockedAt: LocalDateTime?,
    val progress: Float, // 0-1 progress toward unlocking
    val tier: AchievementTier
)

/**
 * Types of achievements.
 */
enum class AchievementType(val category: String, val iconEmoji: String, val title: String) {
    // Streak achievements
    STREAK_3("Streak", "🔥", "3-Tage-Serie"),
    STREAK_7("Streak", "🔥", "Wochenserie"),
    STREAK_30("Streak", "🔥", "Monatsserie"),
    STREAK_100("Streak", "💪", "100-Tage-Held"),
    STREAK_365("Streak", "🏆", "Jahreschampion"),

    // XP achievements
    XP_100("Experience", "⭐", "100 XP"),
    XP_1000("Experience", "⭐", "1000 XP"),
    XP_5000("Experience", "🌟", "5000 XP"),
    XP_10000("Experience", "🌟", "10000 XP"),
    XP_50000("Experience", "💫", "Meister"),

    // Lesson achievements
    FIRST_LESSON("Lessons", "📚", "Erste Lektion"),
    LESSONS_10("Lessons", "📚", "10 Lektionen"),
    LESSONS_50("Lessons", "📖", "50 Lektionen"),
    LESSONS_100("Lessons", "🎓", "Gelehrter"),
    PERFECT_LESSON("Lessons", "✨", "Perfekt!"),
    PERFECT_LESSONS_10("Lessons", "💎", "Diamantlektion"),

    // Vocabulary achievements
    VOCAB_50("Vocabulary", "📝", "50 Vokabeln"),
    VOCAB_200("Vocabulary", "📝", "200 Vokabeln"),
    VOCAB_500("Vocabulary", "🧠", "Wortkenner"),
    VOCAB_1000("Vocabulary", "🧠", "Wortmeister"),

    // Time achievements
    TIME_1_HOUR("Time", "⏰", "1 Stunde"),
    TIME_10_HOURS("Time", "⏰", "10 Stunden"),
    TIME_50_HOURS("Time", "⌛", "Zeitinvestor"),

    // Special achievements
    NIGHT_OWL("Special", "🦉", "Nachteule"), // Learn after 10pm
    EARLY_BIRD("Special", "🐦", "Frühaufsteher"), // Learn before 7am
    WEEKEND_WARRIOR("Special", "⚔️", "Wochenendkämpfer"), // Complete 5 lessons on weekend
    POLYGLOT("Special", "🌍", "Polyglott"), // Learn 3+ languages
    PERFECTIONIST("Special", "💯", "Perfektionist") // 10 perfect lessons in a row
}

/**
 * Achievement tiers.
 */
enum class AchievementTier(val displayName: String, val xpBonus: Int) {
    BRONZE("Bronze", 10),
    SILVER("Silver", 25),
    GOLD("Gold", 50),
    PLATINUM("Platinum", 100),
    DIAMOND("Diamond", 200)
}
