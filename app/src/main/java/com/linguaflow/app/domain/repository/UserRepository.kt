package com.linguaflow.app.domain.repository

import com.linguaflow.app.domain.model.DarkModePreference
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.LanguageLevel
import com.linguaflow.app.domain.model.User
import com.linguaflow.app.domain.model.UserSettings
import com.linguaflow.app.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user-related operations.
 */
interface UserRepository {

    /**
     * Get current logged-in user as a Flow.
     */
    fun getCurrentUser(): Flow<User?>

    /**
     * Check if onboarding has been completed.
     */
    fun hasCompletedOnboarding(): Flow<Boolean>

    /**
     * Create a new user during onboarding.
     */
    suspend fun createUser(
        displayName: String,
        nativeLanguage: Language,
        learningLanguage: Language,
        level: LanguageLevel = LanguageLevel.A1,
        dailyGoalMinutes: Int = 10
    ): Result<User>

    /**
     * Update user profile information.
     */
    suspend fun updateUserProfile(
        displayName: String? = null,
        avatarUrl: String? = null
    ): Result<Unit>

    /**
     * Update user settings.
     */
    suspend fun updateSettings(settings: UserSettings): Result<Unit>

    /**
     * Add a new language to learn.
     */
    suspend fun addLearningLanguage(language: Language): Result<Unit>

    /**
     * Remove a language from learning list.
     */
    suspend fun removeLearningLanguage(language: Language): Result<Unit>

    /**
     * Mark onboarding as completed.
     */
    suspend fun completeOnboarding(): Result<Unit>

    /**
     * Get user's dark mode preference.
     */
    fun getDarkModePreference(): Flow<DarkModePreference>

    /**
     * Set user's dark mode preference.
     */
    suspend fun setDarkModePreference(preference: DarkModePreference): Result<Unit>

    /**
     * Update dark mode preference.
     */
    suspend fun updateDarkModePreference(enabled: Boolean)

    /**
     * Update notification preference.
     */
    suspend fun updateNotificationPreference(enabled: Boolean)

    /**
     * Update daily learning goal.
     */
    suspend fun updateDailyGoal(minutes: Int)

    /**
     * Set active course.
     */
    suspend fun setActiveCourse(courseId: String)

    /**
     * Logout user.
     */
    suspend fun logout()

    /**
     * Clear all user data (logout).
     */
    suspend fun clearUserData(): Result<Unit>
}
