package com.linguaflow.app.domain.engine

import com.linguaflow.app.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the league/competitive system.
 * 
 * Features:
 * - Weekly competitions
 * - Promotions/Relegations
 * - Leaderboard tracking
 * - Rewards calculation
 */
@Singleton
class LeagueManager @Inject constructor() {
    
    private val _leagueState = MutableStateFlow(createInitialState())
    val leagueState: StateFlow<LeagueState> = _leagueState.asStateFlow()
    
    /**
     * Add XP to current week's total.
     */
    fun addWeeklyXP(xp: Int) {
        val currentState = _leagueState.value
        val newWeeklyXP = currentState.weeklyXP + xp
        
        // Calculate new rank based on XP
        val newLeaderboard = updateLeaderboardWithXP(currentState.leaderboard, newWeeklyXP)
        val newRank = newLeaderboard.find { it.isCurrentUser }?.rank ?: currentState.currentRank
        
        _leagueState.value = currentState.copy(
            weeklyXP = newWeeklyXP,
            currentRank = newRank,
            leaderboard = newLeaderboard,
            isInPromotionZone = newRank <= currentState.promotionZone,
            isInRelegationZone = newRank > (LeagueState.LEADERBOARD_SIZE - currentState.relegationZone)
        )
    }
    
    /**
     * Process end of week and determine promotion/relegation.
     */
    fun processWeekEnd(): WeekResult {
        val currentState = _leagueState.value
        val finalRank = currentState.currentRank
        val league = currentState.currentLeague
        
        val result = when {
            // Promotion
            finalRank <= currentState.promotionZone && league != League.DIAMOND -> {
                val newLeague = league.getNextLeague() ?: league
                val reward = LeagueReward.calculateReward(league, finalRank)
                WeekResult.Promoted(
                    newLeague = newLeague,
                    finalRank = finalRank,
                    totalXP = currentState.weeklyXP,
                    gemsEarned = reward.gemsReward
                )
            }
            // Relegation
            finalRank > (LeagueState.LEADERBOARD_SIZE - currentState.relegationZone) && league != League.BRONZE -> {
                val newLeague = league.getPreviousLeague() ?: league
                WeekResult.Relegated(
                    newLeague = newLeague,
                    finalRank = finalRank,
                    totalXP = currentState.weeklyXP
                )
            }
            // Maintained
            else -> {
                WeekResult.Maintained(
                    league = league,
                    finalRank = finalRank,
                    totalXP = currentState.weeklyXP
                )
            }
        }
        
        // Update state with new league/week
        val newLeague = when (result) {
            is WeekResult.Promoted -> result.newLeague
            is WeekResult.Relegated -> result.newLeague
            is WeekResult.Maintained -> result.league
        }
        
        _leagueState.value = createInitialState().copy(
            currentLeague = newLeague,
            previousWeekResult = result
        )
        
        return result
    }
    
    /**
     * Check if week has ended.
     */
    fun hasWeekEnded(): Boolean {
        return System.currentTimeMillis() >= _leagueState.value.weekEndsAt
    }
    
    /**
     * Get time remaining in current week.
     */
    fun getTimeRemainingMs(): Long {
        return _leagueState.value.weekEndsAt - System.currentTimeMillis()
    }
    
    /**
     * Get formatted time remaining.
     */
    fun getTimeRemainingFormatted(): String {
        val remaining = getTimeRemainingMs()
        if (remaining <= 0) return "Woche beendet"
        
        val days = remaining / (24 * 60 * 60 * 1000)
        val hours = (remaining / (60 * 60 * 1000)) % 24
        val minutes = (remaining / (60 * 1000)) % 60
        
        return when {
            days > 0 -> "${days}T ${hours}Std"
            hours > 0 -> "${hours}Std ${minutes}Min"
            else -> "${minutes}Min"
        }
    }
    
    /**
     * Get XP needed to reach promotion zone.
     */
    fun getXPToPromotionZone(): Int {
        val currentState = _leagueState.value
        if (currentState.isInPromotionZone) return 0
        
        val promotionThreshold = currentState.leaderboard
            .find { it.rank == currentState.promotionZone }
            ?.weeklyXP ?: 0
        
        return maxOf(0, promotionThreshold - currentState.weeklyXP + 1)
    }
    
    /**
     * Get XP needed to escape relegation zone.
     */
    fun getXPToSafety(): Int {
        val currentState = _leagueState.value
        if (!currentState.isInRelegationZone) return 0
        
        val safetyThreshold = currentState.leaderboard
            .find { it.rank == LeagueState.LEADERBOARD_SIZE - currentState.relegationZone }
            ?.weeklyXP ?: 0
        
        return maxOf(0, safetyThreshold - currentState.weeklyXP + 1)
    }
    
    /**
     * Reset for new week.
     */
    fun resetForNewWeek() {
        val currentState = _leagueState.value
        _leagueState.value = createInitialState().copy(
            currentLeague = currentState.currentLeague
        )
    }
    
    private fun createInitialState(): LeagueState {
        val weekEnd = getWeekEndTimestamp()
        val mockLeaderboard = generateMockLeaderboard()
        
        return LeagueState(
            currentLeague = League.BRONZE,
            currentRank = 15,
            weeklyXP = 0,
            leaderboard = mockLeaderboard,
            weekEndsAt = weekEnd,
            promotionZone = LeagueState.DEFAULT_PROMOTION_ZONE,
            relegationZone = LeagueState.DEFAULT_RELEGATION_ZONE,
            isInPromotionZone = false,
            isInRelegationZone = false
        )
    }
    
    private fun getWeekEndTimestamp(): Long {
        val calendar = Calendar.getInstance()
        // Set to next Sunday at 23:59:59
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        
        // If today is Sunday, add a week
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.WEEK_OF_YEAR, 1)
        }
        
        return calendar.timeInMillis
    }
    
    private fun generateMockLeaderboard(): List<LeaderboardEntry> {
        val names = listOf(
            "Anna", "Max", "Sophie", "Leon", "Emma", "Felix", "Mia", "Paul",
            "Hannah", "Tim", "Lea", "Jonas", "Laura", "Ben", "Julia",
            "Lukas", "Marie", "Noah", "Lena", "Elias", "Lisa", "David",
            "Sarah", "Tom", "Johanna", "Jan", "Nina", "Erik", "Carla", "Moritz"
        )
        
        return names.mapIndexed { index, name ->
            LeaderboardEntry(
                rank = index + 1,
                userId = "user_$index",
                username = name,
                avatarUrl = null,
                weeklyXP = (1000 - index * 30 + (0..50).random()),
                isCurrentUser = index == 14,
                streak = (0..100).random()
            )
        }.sortedByDescending { it.weeklyXP }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
    }
    
    private fun updateLeaderboardWithXP(
        leaderboard: List<LeaderboardEntry>,
        newXP: Int
    ): List<LeaderboardEntry> {
        return leaderboard.map { entry ->
            if (entry.isCurrentUser) {
                entry.copy(weeklyXP = newXP)
            } else {
                entry
            }
        }.sortedByDescending { it.weeklyXP }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
    }
}
