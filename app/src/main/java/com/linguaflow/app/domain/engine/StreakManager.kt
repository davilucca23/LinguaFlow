package com.linguaflow.app.domain.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages user learning streaks with freeze protection.
 * 
 * Features:
 * - Track consecutive days of learning
 * - Streak freeze to protect against losing streak
 * - Milestone celebrations (7, 30, 100, 365 days)
 * - Weekend/vacation mode
 */
@Singleton
class StreakManager @Inject constructor() {
    
    private val _streakState = MutableStateFlow(StreakState())
    val streakState: StateFlow<StreakState> = _streakState.asStateFlow()
    
    /**
     * Record that user completed a lesson today.
     */
    fun recordLessonCompletion(): StreakResult {
        val currentState = _streakState.value
        val today = LocalDate.now(ZoneId.systemDefault())
        val lastActive = currentState.lastActiveDate
        
        // Already completed today
        if (lastActive == today) {
            return StreakResult.AlreadyCompletedToday(currentState)
        }
        
        val daysSinceLastActive = lastActive?.let { 
            ChronoUnit.DAYS.between(it, today).toInt() 
        } ?: 0
        
        val newState = when {
            // First time or continuing streak
            lastActive == null || daysSinceLastActive == 1 -> {
                currentState.copy(
                    currentStreak = currentState.currentStreak + 1,
                    lastActiveDate = today,
                    longestStreak = maxOf(currentState.longestStreak, currentState.currentStreak + 1),
                    totalDaysActive = currentState.totalDaysActive + 1,
                    todayCompleted = true
                )
            }
            // Same day (already handled above)
            daysSinceLastActive == 0 -> currentState
            // Missed days but have freeze
            daysSinceLastActive > 1 && currentState.streakFreezes > 0 -> {
                val freezesToUse = minOf(daysSinceLastActive - 1, currentState.streakFreezes)
                currentState.copy(
                    currentStreak = currentState.currentStreak + 1,
                    lastActiveDate = today,
                    longestStreak = maxOf(currentState.longestStreak, currentState.currentStreak + 1),
                    totalDaysActive = currentState.totalDaysActive + 1,
                    streakFreezes = currentState.streakFreezes - freezesToUse,
                    todayCompleted = true,
                    freezesUsedThisWeek = currentState.freezesUsedThisWeek + freezesToUse
                )
            }
            // Streak broken
            else -> {
                currentState.copy(
                    currentStreak = 1,
                    lastActiveDate = today,
                    totalDaysActive = currentState.totalDaysActive + 1,
                    todayCompleted = true,
                    previousStreak = currentState.currentStreak
                )
            }
        }
        
        _streakState.value = newState
        
        // Check for milestones
        val milestone = checkMilestone(newState.currentStreak)
        
        return when {
            newState.currentStreak == 1 && currentState.currentStreak > 1 -> 
                StreakResult.StreakLost(newState, currentState.currentStreak)
            milestone != null -> 
                StreakResult.MilestoneReached(newState, milestone)
            else -> 
                StreakResult.StreakContinued(newState)
        }
    }
    
    /**
     * Check if user has completed today's goal.
     */
    fun hasCompletedToday(): Boolean {
        val today = LocalDate.now(ZoneId.systemDefault())
        return _streakState.value.lastActiveDate == today
    }
    
    /**
     * Add streak freezes (purchasable with gems).
     */
    fun addStreakFreeze(amount: Int = 1): Boolean {
        val currentState = _streakState.value
        val maxFreezes = 2 // Max freezes you can hold
        
        if (currentState.streakFreezes >= maxFreezes) {
            return false
        }
        
        _streakState.value = currentState.copy(
            streakFreezes = minOf(currentState.streakFreezes + amount, maxFreezes)
        )
        return true
    }
    
    /**
     * Enable vacation mode (automatic freeze for X days).
     */
    fun enableVacationMode(days: Int): Boolean {
        if (days < 1 || days > 14) return false
        
        val currentState = _streakState.value
        val endDate = LocalDate.now().plusDays(days.toLong())
        
        _streakState.value = currentState.copy(
            vacationModeUntil = endDate,
            isVacationMode = true
        )
        return true
    }
    
    /**
     * Disable vacation mode.
     */
    fun disableVacationMode() {
        val currentState = _streakState.value
        _streakState.value = currentState.copy(
            vacationModeUntil = null,
            isVacationMode = false
        )
    }
    
    /**
     * Check and update streak status (call on app open).
     */
    fun checkStreakStatus(): StreakCheckResult {
        val currentState = _streakState.value
        val today = LocalDate.now(ZoneId.systemDefault())
        val lastActive = currentState.lastActiveDate ?: return StreakCheckResult.FirstTime
        
        // Check vacation mode
        if (currentState.isVacationMode) {
            currentState.vacationModeUntil?.let { endDate ->
                if (today.isAfter(endDate)) {
                    disableVacationMode()
                }
            }
            if (currentState.isVacationMode) {
                return StreakCheckResult.OnVacation(currentState.vacationModeUntil!!)
            }
        }
        
        val daysSinceLastActive = ChronoUnit.DAYS.between(lastActive, today).toInt()
        
        return when {
            daysSinceLastActive == 0 -> StreakCheckResult.CompletedToday
            daysSinceLastActive == 1 -> StreakCheckResult.ContinueStreak(currentState.currentStreak)
            daysSinceLastActive > 1 && currentState.streakFreezes > 0 -> {
                val freezesNeeded = daysSinceLastActive - 1
                if (freezesNeeded <= currentState.streakFreezes) {
                    StreakCheckResult.FreezeWillSave(currentState.currentStreak, freezesNeeded)
                } else {
                    StreakCheckResult.StreakAtRisk(currentState.currentStreak, daysSinceLastActive)
                }
            }
            else -> StreakCheckResult.StreakLost(currentState.currentStreak, daysSinceLastActive)
        }
    }
    
    /**
     * Get days until streak freeze is needed.
     */
    fun getDaysUntilStreakLost(): Int {
        val lastActive = _streakState.value.lastActiveDate ?: return 0
        val today = LocalDate.now(ZoneId.systemDefault())
        val daysSince = ChronoUnit.DAYS.between(lastActive, today).toInt()
        
        return maxOf(0, 1 - daysSince) // 0 if already at risk
    }
    
    /**
     * Check if a streak milestone was reached.
     */
    private fun checkMilestone(streakDays: Int): StreakMilestone? {
        return when (streakDays) {
            3 -> StreakMilestone.DAYS_3
            7 -> StreakMilestone.WEEK_1
            14 -> StreakMilestone.WEEKS_2
            30 -> StreakMilestone.MONTH_1
            50 -> StreakMilestone.DAYS_50
            100 -> StreakMilestone.DAYS_100
            365 -> StreakMilestone.YEAR_1
            else -> null
        }
    }
    
    /**
     * Reset streak (for testing).
     */
    fun reset() {
        _streakState.value = StreakState()
    }
    
    /**
     * Load saved state.
     */
    fun loadState(savedState: StreakState) {
        _streakState.value = savedState
    }
}

/**
 * Current streak state.
 */
data class StreakState(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveDate: LocalDate? = null,
    val totalDaysActive: Int = 0,
    val streakFreezes: Int = 0,
    val todayCompleted: Boolean = false,
    val isVacationMode: Boolean = false,
    val vacationModeUntil: LocalDate? = null,
    val freezesUsedThisWeek: Int = 0,
    val previousStreak: Int = 0 // Last streak before reset
) {
    val isAtRisk: Boolean get() {
        val today = LocalDate.now()
        val daysSince = lastActiveDate?.let { ChronoUnit.DAYS.between(it, today).toInt() } ?: 0
        return daysSince >= 1 && !todayCompleted
    }
}

/**
 * Result of recording a lesson completion.
 */
sealed class StreakResult {
    data class StreakContinued(val state: StreakState) : StreakResult()
    data class MilestoneReached(val state: StreakState, val milestone: StreakMilestone) : StreakResult()
    data class StreakLost(val state: StreakState, val previousStreak: Int) : StreakResult()
    data class AlreadyCompletedToday(val state: StreakState) : StreakResult()
}

/**
 * Result of checking streak status.
 */
sealed class StreakCheckResult {
    data object FirstTime : StreakCheckResult()
    data object CompletedToday : StreakCheckResult()
    data class ContinueStreak(val currentStreak: Int) : StreakCheckResult()
    data class FreezeWillSave(val currentStreak: Int, val freezesNeeded: Int) : StreakCheckResult()
    data class StreakAtRisk(val currentStreak: Int, val daysMissed: Int) : StreakCheckResult()
    data class StreakLost(val previousStreak: Int, val daysMissed: Int) : StreakCheckResult()
    data class OnVacation(val until: LocalDate) : StreakCheckResult()
}

/**
 * Streak milestones for celebrations.
 */
enum class StreakMilestone(
    val days: Int,
    val title: String,
    val xpBonus: Int,
    val gemsBonus: Int
) {
    DAYS_3(3, "3 Tage Streak! 🔥", 50, 5),
    WEEK_1(7, "Eine Woche! 🎉", 100, 10),
    WEEKS_2(14, "2 Wochen Streak! 💪", 150, 15),
    MONTH_1(30, "Ein Monat! 🌟", 300, 30),
    DAYS_50(50, "50 Tage! 🏆", 500, 50),
    DAYS_100(100, "100 Tage Legende! 👑", 1000, 100),
    YEAR_1(365, "Ein ganzes Jahr! 🌍", 3650, 365)
}
