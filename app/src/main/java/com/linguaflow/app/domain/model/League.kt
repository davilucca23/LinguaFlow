package com.linguaflow.app.domain.model

import androidx.compose.ui.graphics.Color

/**
 * League system for competitive learning.
 * Users compete weekly for XP within their league.
 * Top performers advance, bottom performers get demoted.
 */
data class LeagueState(
    val currentLeague: League,
    val currentRank: Int,
    val weeklyXP: Int,
    val leaderboard: List<LeaderboardEntry>,
    val weekEndsAt: Long, // Timestamp when current week ends
    val promotionZone: Int, // Ranks that get promoted (e.g., top 10)
    val relegationZone: Int, // Ranks that get relegated (e.g., bottom 5)
    val isInPromotionZone: Boolean,
    val isInRelegationZone: Boolean,
    val previousWeekResult: WeekResult? = null
) {
    companion object {
        const val LEADERBOARD_SIZE = 30 // Users per league group
        const val DEFAULT_PROMOTION_ZONE = 10
        const val DEFAULT_RELEGATION_ZONE = 5
    }
}

/**
 * Available leagues (lowest to highest).
 */
enum class League(
    val displayName: String,
    val tier: Int,
    val iconEmoji: String,
    val colorHex: Long,
    val xpMultiplier: Float,
    val minXPToUnlock: Int
) {
    BRONZE(
        displayName = "Bronze",
        tier = 1,
        iconEmoji = "🥉",
        colorHex = 0xFFCD7F32,
        xpMultiplier = 1.0f,
        minXPToUnlock = 0
    ),
    SILVER(
        displayName = "Silber",
        tier = 2,
        iconEmoji = "🥈",
        colorHex = 0xFFC0C0C0,
        xpMultiplier = 1.1f,
        minXPToUnlock = 500
    ),
    GOLD(
        displayName = "Gold",
        tier = 3,
        iconEmoji = "🥇",
        colorHex = 0xFFFFD700,
        xpMultiplier = 1.2f,
        minXPToUnlock = 1500
    ),
    SAPPHIRE(
        displayName = "Saphir",
        tier = 4,
        iconEmoji = "💎",
        colorHex = 0xFF0F52BA,
        xpMultiplier = 1.3f,
        minXPToUnlock = 3000
    ),
    RUBY(
        displayName = "Rubin",
        tier = 5,
        iconEmoji = "❤️",
        colorHex = 0xFFE0115F,
        xpMultiplier = 1.4f,
        minXPToUnlock = 5000
    ),
    EMERALD(
        displayName = "Smaragd",
        tier = 6,
        iconEmoji = "💚",
        colorHex = 0xFF50C878,
        xpMultiplier = 1.5f,
        minXPToUnlock = 8000
    ),
    AMETHYST(
        displayName = "Amethyst",
        tier = 7,
        iconEmoji = "💜",
        colorHex = 0xFF9966CC,
        xpMultiplier = 1.6f,
        minXPToUnlock = 12000
    ),
    PEARL(
        displayName = "Perle",
        tier = 8,
        iconEmoji = "⚪",
        colorHex = 0xFFF0EAD6,
        xpMultiplier = 1.7f,
        minXPToUnlock = 18000
    ),
    OBSIDIAN(
        displayName = "Obsidian",
        tier = 9,
        iconEmoji = "⬛",
        colorHex = 0xFF0B1215,
        xpMultiplier = 1.8f,
        minXPToUnlock = 25000
    ),
    DIAMOND(
        displayName = "Diamant",
        tier = 10,
        iconEmoji = "💎",
        colorHex = 0xFFB9F2FF,
        xpMultiplier = 2.0f,
        minXPToUnlock = 35000
    );
    
    val color: Color get() = Color(colorHex)
    
    fun getNextLeague(): League? {
        return entries.find { it.tier == this.tier + 1 }
    }
    
    fun getPreviousLeague(): League? {
        return entries.find { it.tier == this.tier - 1 }
    }
    
    companion object {
        fun fromTier(tier: Int): League? = entries.find { it.tier == tier }
    }
}

/**
 * Entry in the weekly leaderboard.
 */
data class LeaderboardEntry(
    val rank: Int,
    val userId: String,
    val username: String,
    val avatarUrl: String?,
    val weeklyXP: Int,
    val isCurrentUser: Boolean = false,
    val streak: Int = 0,
    val currentLeague: League = League.BRONZE
)

/**
 * Result of a week's competition.
 */
sealed class WeekResult {
    data class Promoted(
        val newLeague: League,
        val finalRank: Int,
        val totalXP: Int,
        val gemsEarned: Int
    ) : WeekResult()
    
    data class Maintained(
        val league: League,
        val finalRank: Int,
        val totalXP: Int
    ) : WeekResult()
    
    data class Relegated(
        val newLeague: League,
        val finalRank: Int,
        val totalXP: Int
    ) : WeekResult()
}

/**
 * Rewards for league placements.
 */
data class LeagueReward(
    val league: League,
    val rank: Int,
    val gemsReward: Int,
    val xpBonus: Int,
    val specialReward: String? = null
) {
    companion object {
        fun calculateReward(league: League, rank: Int): LeagueReward {
            val baseGems = when {
                rank == 1 -> 50
                rank == 2 -> 30
                rank == 3 -> 20
                rank <= 5 -> 15
                rank <= 10 -> 10
                rank <= 20 -> 5
                else -> 2
            }
            
            val leagueMultiplier = league.tier
            val totalGems = baseGems * leagueMultiplier
            
            val xpBonus = when {
                rank == 1 -> 500
                rank == 2 -> 300
                rank == 3 -> 200
                rank <= 10 -> 100
                else -> 50
            }
            
            val specialReward = when {
                rank == 1 && league == League.DIAMOND -> "Exklusiver Avatar-Rahmen"
                rank == 1 -> "Gewinner-Badge ${league.displayName}"
                else -> null
            }
            
            return LeagueReward(
                league = league,
                rank = rank,
                gemsReward = totalGems,
                xpBonus = xpBonus,
                specialReward = specialReward
            )
        }
    }
}
