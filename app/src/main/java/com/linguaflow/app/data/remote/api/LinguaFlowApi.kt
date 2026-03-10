package com.linguaflow.app.data.remote.api

import com.linguaflow.app.data.remote.dto.CourseDto
import com.linguaflow.app.data.remote.dto.LessonDto
import com.linguaflow.app.data.remote.dto.LeaderboardDto
import com.linguaflow.app.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API service for LinguaFlow backend.
 */
interface LinguaFlowApi {

    // User endpoints
    @POST("users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<UserDto>

    @GET("users/me")
    suspend fun getCurrentUser(): Response<UserDto>

    @PUT("users/me")
    suspend fun updateUser(@Body request: UpdateUserRequest): Response<UserDto>

    // Course endpoints
    @GET("courses")
    suspend fun getCourses(
        @Query("language") language: String,
        @Query("fromLanguage") fromLanguage: String
    ): Response<List<CourseDto>>

    @GET("courses/{courseId}")
    suspend fun getCourse(@Path("courseId") courseId: String): Response<CourseDto>

    @GET("courses/{courseId}/download")
    suspend fun downloadCourse(@Path("courseId") courseId: String): Response<CourseDownloadDto>

    // Lesson endpoints
    @GET("lessons/{lessonId}")
    suspend fun getLesson(@Path("lessonId") lessonId: String): Response<LessonDto>

    @POST("lessons/{lessonId}/complete")
    suspend fun completeLesson(
        @Path("lessonId") lessonId: String,
        @Body request: CompleteLessonRequest
    ): Response<CompleteLessonResponse>

    // Progress endpoints
    @POST("progress/xp")
    suspend fun addXp(@Body request: AddXpRequest): Response<AddXpResponse>

    @GET("progress/streaks")
    suspend fun getStreakData(): Response<StreakDataDto>

    // Leaderboard
    @GET("leaderboard/weekly")
    suspend fun getWeeklyLeaderboard(): Response<LeaderboardDto>

    // Sync
    @POST("sync")
    suspend fun syncProgress(@Body request: SyncRequest): Response<SyncResponse>
}

// Request/Response data classes
data class CreateUserRequest(
    val displayName: String,
    val nativeLanguage: String,
    val learningLanguage: String
)

data class UpdateUserRequest(
    val displayName: String? = null,
    val avatarUrl: String? = null,
    val settings: UserSettingsDto? = null
)

data class UserSettingsDto(
    val dailyGoalMinutes: Int,
    val notificationsEnabled: Boolean,
    val reminderTime: String?,
    val soundEnabled: Boolean,
    val hapticFeedbackEnabled: Boolean,
    val darkModePreference: String
)

data class CourseDownloadDto(
    val course: CourseDto,
    val lessons: List<LessonDto>
)

data class CompleteLessonRequest(
    val score: Float,
    val xpEarned: Int,
    val perfectScore: Boolean,
    val timeSpentSeconds: Int
)

data class CompleteLessonResponse(
    val xpEarned: Int,
    val totalXp: Int,
    val streakBonus: Int,
    val newAchievements: List<String>
)

data class AddXpRequest(
    val xp: Int,
    val source: String,
    val languageCode: String
)

data class AddXpResponse(
    val xpAdded: Int,
    val totalXp: Int,
    val leveledUp: Boolean,
    val newLevel: String?
)

data class StreakDataDto(
    val currentStreak: Int,
    val longestStreak: Int,
    val lastActivityDate: String,
    val streakFreezeAvailable: Boolean
)

data class SyncRequest(
    val lastSyncTimestamp: Long,
    val localProgress: List<LocalProgressDto>
)

data class LocalProgressDto(
    val lessonId: String,
    val completedAt: Long,
    val score: Float,
    val xpEarned: Int
)

data class SyncResponse(
    val success: Boolean,
    val serverTimestamp: Long,
    val conflicts: List<String>
)
