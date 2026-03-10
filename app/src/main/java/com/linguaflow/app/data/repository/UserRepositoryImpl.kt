package com.linguaflow.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.linguaflow.app.data.local.dao.UserDao
import com.linguaflow.app.data.local.entity.LearningLanguageEntity
import com.linguaflow.app.data.local.entity.UserEntity
import com.linguaflow.app.di.IoDispatcher
import com.linguaflow.app.domain.model.DarkModePreference
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.LanguageLevel
import com.linguaflow.app.domain.model.LearningLanguage
import com.linguaflow.app.domain.model.User
import com.linguaflow.app.domain.model.UserSettings
import com.linguaflow.app.domain.repository.UserRepository
import com.linguaflow.app.util.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val dataStore: DataStore<Preferences>,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : UserRepository {

    /**
     * Generates course ID from target language and native language.
     * Format: {targetLanguageCode}_{nativeLanguageCode} (e.g., "russian_de", "spanish_de")
     */
    private fun generateCourseId(targetLanguage: Language, nativeLanguage: Language = Language.GERMAN): String {
        return "${targetLanguage.code}_${nativeLanguage.code}"
    }

    private object PrefsKeys {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val CURRENT_USER_ID = stringPreferencesKey("current_user_id")
    }

    override fun getCurrentUser(): Flow<User?> {
        return userDao.getCurrentUser()
            .combine(userDao.getLearningLanguages("default_user")) { userEntity, languages ->
                userEntity?.toDomain(languages)
            }
            .flowOn(ioDispatcher)
    }

    override fun hasCompletedOnboarding(): Flow<Boolean> {
        return dataStore.data.map { prefs ->
            prefs[PrefsKeys.ONBOARDING_COMPLETE] ?: false
        }
    }

    override suspend fun createUser(
        displayName: String,
        nativeLanguage: Language,
        learningLanguage: Language,
        level: LanguageLevel,
        dailyGoalMinutes: Int
    ): Result<User> = withContext(ioDispatcher) {
        Result.runCatching {
            val userId = "default_user"
            val now = LocalDateTime.now()
            
            // Generate course ID based on selected language
            val activeCourseId = generateCourseId(learningLanguage, nativeLanguage)

            val userEntity = UserEntity(
                id = userId,
                displayName = displayName,
                email = null,
                avatarUrl = null,
                nativeLanguageCode = nativeLanguage.code,
                totalXp = 0,
                currentStreak = 0,
                longestStreak = 0,
                createdAt = now,
                lastActiveAt = now,
                isPremium = false,
                dailyGoalMinutes = dailyGoalMinutes,
                notificationsEnabled = true,
                reminderTime = "19:00",
                soundEnabled = true,
                hapticFeedbackEnabled = true,
                darkModePreference = DarkModePreference.SYSTEM.name,
                activeCourseId = activeCourseId  // Set active course on creation
            )

            val learningLanguageEntity = LearningLanguageEntity(
                userId = userId,
                languageCode = learningLanguage.code,
                currentLevelCode = level.code,
                totalXp = 0,
                startedAt = now
            )

            userDao.insertUser(userEntity)
            userDao.insertLearningLanguage(learningLanguageEntity)

            userEntity.toDomain(listOf(learningLanguageEntity))
        }
    }

    override suspend fun updateUserProfile(
        displayName: String?,
        avatarUrl: String?
    ): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            // Implementation would update specific fields
            Unit
        }
    }

    override suspend fun updateSettings(settings: UserSettings): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            // Implementation would update settings
            Unit
        }
    }

    override suspend fun addLearningLanguage(language: Language): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            val entity = LearningLanguageEntity(
                userId = "default_user",
                languageCode = language.code,
                currentLevelCode = LanguageLevel.A1.code,
                totalXp = 0,
                startedAt = LocalDateTime.now()
            )
            userDao.insertLearningLanguage(entity)
            
            // Also set this as the active course
            val courseId = generateCourseId(language)
            userDao.updateActiveCourse("default_user", courseId)
            
            kotlin.Unit
        }
    }

    override suspend fun removeLearningLanguage(language: Language): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            userDao.deleteLearningLanguage("default_user", language.code)
            kotlin.Unit
        }
    }

    override suspend fun completeOnboarding(): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            dataStore.edit { prefs ->
                prefs[PrefsKeys.ONBOARDING_COMPLETE] = true
            }
            kotlin.Unit
        }
    }

    override fun getDarkModePreference(): Flow<DarkModePreference> {
        return dataStore.data.map { prefs ->
            val value = prefs[PrefsKeys.DARK_MODE] ?: DarkModePreference.SYSTEM.name
            DarkModePreference.valueOf(value)
        }
    }

    override suspend fun setDarkModePreference(preference: DarkModePreference): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            dataStore.edit { prefs ->
                prefs[PrefsKeys.DARK_MODE] = preference.name
            }
            kotlin.Unit
        }
    }

    override suspend fun updateDarkModePreference(enabled: Boolean) {
        withContext(ioDispatcher) {
            val preference = if (enabled) DarkModePreference.DARK else DarkModePreference.LIGHT
            dataStore.edit { prefs ->
                prefs[PrefsKeys.DARK_MODE] = preference.name
            }
        }
    }

    override suspend fun updateNotificationPreference(enabled: Boolean) {
        withContext(ioDispatcher) {
            userDao.updateNotificationPreference("default_user", enabled)
        }
    }

    override suspend fun updateDailyGoal(minutes: Int) {
        withContext(ioDispatcher) {
            userDao.updateDailyGoal("default_user", minutes)
        }
    }

    override suspend fun setActiveCourse(courseId: String) {
        withContext(ioDispatcher) {
            userDao.updateActiveCourse("default_user", courseId)
        }
    }

    override suspend fun logout() {
        withContext(ioDispatcher) {
            dataStore.edit { it.clear() }
        }
    }

    override suspend fun clearUserData(): Result<kotlin.Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            userDao.deleteAllUsers()
            dataStore.edit { it.clear() }
            kotlin.Unit
        }
    }

    // Mapping functions
    private fun UserEntity.toDomain(languages: List<LearningLanguageEntity>): User {
        return User(
            id = id,
            displayName = displayName,
            email = email,
            avatarUrl = avatarUrl,
            nativeLanguage = Language.fromCode(nativeLanguageCode) ?: Language.ENGLISH,
            learningLanguages = languages.map { it.toDomain() },
            activeCourseId = activeCourseId,
            totalXp = totalXp,
            lessonsCompleted = lessonsCompleted,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            createdAt = createdAt,
            lastActiveAt = lastActiveAt,
            isPremium = isPremium,
            settings = UserSettings(
                dailyGoalMinutes = dailyGoalMinutes,
                notificationsEnabled = notificationsEnabled,
                reminderTime = reminderTime,
                soundEnabled = soundEnabled,
                hapticFeedbackEnabled = hapticFeedbackEnabled,
                darkModePreference = DarkModePreference.valueOf(darkModePreference)
            )
        )
    }

    private fun LearningLanguageEntity.toDomain(): LearningLanguage {
        return LearningLanguage(
            language = Language.fromCode(languageCode) ?: Language.ENGLISH,
            currentLevel = LanguageLevel.fromCode(currentLevelCode) ?: LanguageLevel.A1,
            totalXp = totalXp,
            startedAt = startedAt
        )
    }
}
