package com.linguaflow.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.linguaflow.app.data.local.entity.LearningLanguageEntity
import com.linguaflow.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for User operations.
 */
@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users LIMIT 1")
    fun getCurrentUser(): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUser(userId: String)

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()

    // Learning languages
    @Query("SELECT * FROM learning_languages WHERE userId = :userId")
    fun getLearningLanguages(userId: String): Flow<List<LearningLanguageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearningLanguage(language: LearningLanguageEntity)

    @Query("DELETE FROM learning_languages WHERE userId = :userId AND languageCode = :languageCode")
    suspend fun deleteLearningLanguage(userId: String, languageCode: String)

    @Query("UPDATE learning_languages SET totalXp = totalXp + :xp WHERE userId = :userId AND languageCode = :languageCode")
    suspend fun addXpToLanguage(userId: String, languageCode: String, xp: Int)

    @Query("UPDATE users SET lastActiveAt = :timestamp WHERE id = :userId")
    suspend fun updateLastActive(userId: String, timestamp: Long)

    @Query("UPDATE users SET currentStreak = :streak WHERE id = :userId")
    suspend fun updateStreak(userId: String, streak: Int)

    @Query("UPDATE users SET totalXp = totalXp + :xp WHERE id = :userId")
    suspend fun addTotalXp(userId: String, xp: Int)

    @Query("UPDATE users SET notificationsEnabled = :enabled WHERE id = :userId")
    suspend fun updateNotificationPreference(userId: String, enabled: Boolean)

    @Query("UPDATE users SET dailyGoalMinutes = :minutes WHERE id = :userId")
    suspend fun updateDailyGoal(userId: String, minutes: Int)

    @Query("UPDATE users SET activeCourseId = :courseId WHERE id = :userId")
    suspend fun updateActiveCourse(userId: String, courseId: String)
}
