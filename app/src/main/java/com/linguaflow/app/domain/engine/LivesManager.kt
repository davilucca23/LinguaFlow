package com.linguaflow.app.domain.engine

import com.linguaflow.app.domain.model.LivesConfig
import com.linguaflow.app.domain.model.LivesRefillMethod
import com.linguaflow.app.domain.model.LivesResult
import com.linguaflow.app.domain.model.LivesState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the Lives/Hearts system for the language learning app.
 * 
 * Features:
 * - 5 lives max (like Duolingo)
 * - Lose 1 life on wrong answer
 * - Lives regenerate every 30 minutes
 * - Can refill via practice, ads, or gems
 * - Premium users get unlimited lives
 */
@Singleton
class LivesManager @Inject constructor() {
    
    private val config = LivesConfig()
    
    private val _livesState = MutableStateFlow(
        LivesState(
            currentLives = config.maxLives,
            maxLives = config.maxLives,
            nextLifeRegenerationTime = null,
            timeUntilNextLife = null,
            hasUnlimitedLives = false,
            unlimitedLivesExpiry = null
        )
    )
    val livesState: StateFlow<LivesState> = _livesState.asStateFlow()
    
    /**
     * Called when user answers incorrectly.
     * Decrements lives by 1 unless user has unlimited lives.
     */
    fun loseLife(): LivesResult {
        val currentState = _livesState.value
        
        // Premium users don't lose lives
        if (currentState.hasUnlimitedLives) {
            return LivesResult.Success(currentState)
        }
        
        // Already at 0
        if (currentState.currentLives <= 0) {
            val timeUntil = currentState.timeUntilNextLife ?: config.regenerationTimeMs
            return LivesResult.NoLivesRemaining(timeUntil)
        }
        
        val newLives = currentState.currentLives - 1
        val now = System.currentTimeMillis()
        
        // Start regeneration timer if not already running and not full
        val nextRegen = if (currentState.nextLifeRegenerationTime == null) {
            now + config.regenerationTimeMs
        } else {
            currentState.nextLifeRegenerationTime
        }
        
        val newState = currentState.copy(
            currentLives = newLives,
            nextLifeRegenerationTime = if (newLives < config.maxLives) nextRegen else null,
            timeUntilNextLife = if (newLives < config.maxLives) nextRegen - now else null
        )
        
        _livesState.value = newState
        
        return if (newLives > 0) {
            LivesResult.Success(newState)
        } else {
            LivesResult.NoLivesRemaining(config.regenerationTimeMs)
        }
    }
    
    /**
     * Add lives back (from practice, ads, etc.)
     */
    fun addLife(amount: Int = 1, method: LivesRefillMethod): LivesResult {
        val currentState = _livesState.value
        
        if (currentState.isFull && !currentState.hasUnlimitedLives) {
            return LivesResult.AlreadyFull
        }
        
        val newLives = minOf(currentState.currentLives + amount, config.maxLives)
        val now = System.currentTimeMillis()
        
        val newState = currentState.copy(
            currentLives = newLives,
            nextLifeRegenerationTime = if (newLives < config.maxLives) {
                now + config.regenerationTimeMs
            } else null,
            timeUntilNextLife = if (newLives < config.maxLives) {
                config.regenerationTimeMs
            } else null
        )
        
        _livesState.value = newState
        return LivesResult.Success(newState)
    }
    
    /**
     * Refill all lives to max.
     */
    fun refillAllLives(): LivesResult {
        val currentState = _livesState.value
        
        val newState = currentState.copy(
            currentLives = config.maxLives,
            nextLifeRegenerationTime = null,
            timeUntilNextLife = null
        )
        
        _livesState.value = newState
        return LivesResult.Success(newState)
    }
    
    /**
     * Enable unlimited lives (premium feature).
     */
    fun enableUnlimitedLives(expiryTime: Long? = null): LivesResult {
        val currentState = _livesState.value
        
        val newState = currentState.copy(
            hasUnlimitedLives = true,
            unlimitedLivesExpiry = expiryTime,
            currentLives = config.maxLives,
            nextLifeRegenerationTime = null,
            timeUntilNextLife = null
        )
        
        _livesState.value = newState
        return LivesResult.Success(newState)
    }
    
    /**
     * Disable unlimited lives.
     */
    fun disableUnlimitedLives(): LivesResult {
        val currentState = _livesState.value
        
        val newState = currentState.copy(
            hasUnlimitedLives = false,
            unlimitedLivesExpiry = null
        )
        
        _livesState.value = newState
        return LivesResult.Success(newState)
    }
    
    /**
     * Check and process time-based regeneration.
     * Should be called periodically (e.g., on app foreground).
     */
    fun checkRegeneration(): LivesResult {
        val currentState = _livesState.value
        
        // Already full or has unlimited
        if (currentState.isFull || currentState.hasUnlimitedLives) {
            return LivesResult.Success(currentState)
        }
        
        val now = System.currentTimeMillis()
        val nextRegen = currentState.nextLifeRegenerationTime ?: return LivesResult.Success(currentState)
        
        // Check if regeneration time has passed
        if (now >= nextRegen) {
            val timePassed = now - (nextRegen - config.regenerationTimeMs)
            val livesToAdd = (timePassed / config.regenerationTimeMs).toInt().coerceAtLeast(1)
            val newLives = minOf(currentState.currentLives + livesToAdd, config.maxLives)
            
            val newState = currentState.copy(
                currentLives = newLives,
                nextLifeRegenerationTime = if (newLives < config.maxLives) {
                    now + config.regenerationTimeMs
                } else null,
                timeUntilNextLife = if (newLives < config.maxLives) {
                    config.regenerationTimeMs
                } else null
            )
            
            _livesState.value = newState
            return LivesResult.Success(newState)
        }
        
        // Update time until next life
        val newState = currentState.copy(
            timeUntilNextLife = nextRegen - now
        )
        _livesState.value = newState
        
        return LivesResult.Success(newState)
    }
    
    /**
     * Check if user can start a lesson (has lives).
     */
    fun canStartLesson(): Boolean {
        val state = _livesState.value
        return state.hasLives
    }
    
    /**
     * Reset all lives (for testing or new user).
     */
    fun reset() {
        _livesState.value = LivesState(
            currentLives = config.maxLives,
            maxLives = config.maxLives,
            nextLifeRegenerationTime = null,
            timeUntilNextLife = null,
            hasUnlimitedLives = false,
            unlimitedLivesExpiry = null
        )
    }
    
    /**
     * Load saved state (from SharedPreferences or Room).
     */
    fun loadState(savedState: LivesState) {
        _livesState.value = savedState
        checkRegeneration() // Process any regeneration that happened while app was closed
    }
    
    /**
     * Get current state for saving.
     */
    fun getStateForSaving(): LivesState = _livesState.value
    
    /**
     * Format time until next life for display.
     */
    fun formatTimeUntilNextLife(): String {
        val timeMs = _livesState.value.timeUntilNextLife ?: return ""
        
        val minutes = (timeMs / 1000 / 60).toInt()
        val seconds = ((timeMs / 1000) % 60).toInt()
        
        return String.format("%02d:%02d", minutes, seconds)
    }
}
