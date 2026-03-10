package com.linguaflow.app.domain.model

/**
 * Lives/Hearts system model - Similar to Duolingo's heart system.
 * Users start with 5 lives and lose one on each wrong answer.
 * Lives regenerate over time or can be refilled through practice/gems.
 */
data class LivesState(
    val currentLives: Int,
    val maxLives: Int,
    val nextLifeRegenerationTime: Long?, // Timestamp when next life regenerates
    val timeUntilNextLife: Long?, // Milliseconds until next life
    val hasUnlimitedLives: Boolean, // Premium feature
    val unlimitedLivesExpiry: Long? // When unlimited expires (null = permanent)
) {
    val hasLives: Boolean get() = currentLives > 0 || hasUnlimitedLives
    val isFull: Boolean get() = currentLives >= maxLives
    val livesLost: Int get() = maxLives - currentLives
    
    companion object {
        const val DEFAULT_MAX_LIVES = 5
        const val REGENERATION_TIME_MS = 30 * 60 * 1000L // 30 minutes per life
        const val PRACTICE_REFILL_AMOUNT = 1 // Lives gained from practice session
    }
}

/**
 * Result of a lives operation.
 */
sealed class LivesResult {
    data class Success(val newState: LivesState) : LivesResult()
    data class NoLivesRemaining(val timeUntilNextLife: Long) : LivesResult()
    data object AlreadyFull : LivesResult()
    data class Error(val message: String) : LivesResult()
}

/**
 * Ways to refill lives.
 */
enum class LivesRefillMethod {
    TIME_REGENERATION,      // Wait for timer
    PRACTICE_SESSION,       // Complete a practice/review session
    WATCH_AD,              // Watch advertisement
    SPEND_GEMS,            // Use in-app currency
    PREMIUM_UNLIMITED      // Premium subscription
}

/**
 * Configuration for the lives system.
 */
data class LivesConfig(
    val maxLives: Int = LivesState.DEFAULT_MAX_LIVES,
    val regenerationTimeMs: Long = LivesState.REGENERATION_TIME_MS,
    val gemsPerLife: Int = 50,
    val practiceSessionsForLife: Int = 1,
    val adRewardLives: Int = 1
)
