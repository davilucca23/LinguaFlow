package com.linguaflow.app.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Data Transfer Object for Lesson with exercises from API.
 */
@JsonClass(generateAdapter = true)
data class LessonDto(
    @Json(name = "id") val id: String,
    @Json(name = "unit_id") val unitId: String,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "order_index") val orderIndex: Int,
    @Json(name = "exercises") val exercises: List<ExerciseDto>,
    @Json(name = "xp_reward") val xpReward: Int,
    @Json(name = "estimated_duration_minutes") val estimatedDurationMinutes: Int,
    @Json(name = "lesson_type") val lessonType: String,
    @Json(name = "required_correct_answers") val requiredCorrectAnswers: Int
)

@JsonClass(generateAdapter = true)
data class ExerciseDto(
    @Json(name = "id") val id: String,
    @Json(name = "order_index") val orderIndex: Int,
    @Json(name = "type") val type: String,
    @Json(name = "instructions") val instructions: String,
    @Json(name = "xp_value") val xpValue: Int,
    @Json(name = "difficulty") val difficulty: String,
    @Json(name = "data") val data: ExerciseDataDto
)

@JsonClass(generateAdapter = true)
data class ExerciseDataDto(
    // Multiple choice
    @Json(name = "question") val question: String? = null,
    @Json(name = "options") val options: List<String>? = null,
    @Json(name = "correct_option_index") val correctOptionIndex: Int? = null,
    
    // Fill in blank
    @Json(name = "sentence") val sentence: String? = null,
    @Json(name = "correct_answer") val correctAnswer: String? = null,
    @Json(name = "accepted_answers") val acceptedAnswers: List<String>? = null,
    @Json(name = "hint") val hint: String? = null,
    @Json(name = "word_bank") val wordBank: List<String>? = null,
    
    // Translation
    @Json(name = "source_text") val sourceText: String? = null,
    @Json(name = "source_language") val sourceLanguage: String? = null,
    @Json(name = "target_language") val targetLanguage: String? = null,
    @Json(name = "correct_translation") val correctTranslation: String? = null,
    @Json(name = "accepted_translations") val acceptedTranslations: List<String>? = null,
    
    // Audio
    @Json(name = "audio_url") val audioUrl: String? = null,
    @Json(name = "transcription") val transcription: String? = null,
    @Json(name = "playback_speed") val playbackSpeed: Float? = null,
    
    // Speaking
    @Json(name = "text_to_speak") val textToSpeak: String? = null,
    @Json(name = "phonetic_transcription") val phoneticTranscription: String? = null,
    @Json(name = "minimum_accuracy_score") val minimumAccuracyScore: Float? = null,
    
    // Matching
    @Json(name = "pairs") val pairs: List<MatchingPairDto>? = null,
    
    // Arrangement
    @Json(name = "correct_sentence") val correctSentence: String? = null,
    @Json(name = "shuffled_words") val shuffledWords: List<String>? = null,
    @Json(name = "distractor_words") val distractorWords: List<String>? = null,
    @Json(name = "translation") val translation: String? = null,
    
    // Image
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "correct_word") val correctWord: String? = null
)

@JsonClass(generateAdapter = true)
data class MatchingPairDto(
    @Json(name = "left") val left: String,
    @Json(name = "right") val right: String,
    @Json(name = "left_audio_url") val leftAudioUrl: String?,
    @Json(name = "right_audio_url") val rightAudioUrl: String?
)

/**
 * Data Transfer Object for Leaderboard from API.
 */
@JsonClass(generateAdapter = true)
data class LeaderboardDto(
    @Json(name = "week_start") val weekStart: String,
    @Json(name = "entries") val entries: List<LeaderboardEntryDto>,
    @Json(name = "user_position") val userPosition: Int,
    @Json(name = "total_users") val totalUsers: Int
)

@JsonClass(generateAdapter = true)
data class LeaderboardEntryDto(
    @Json(name = "user_id") val userId: String,
    @Json(name = "display_name") val displayName: String,
    @Json(name = "avatar_url") val avatarUrl: String?,
    @Json(name = "rank") val rank: Int,
    @Json(name = "xp_this_week") val xpThisWeek: Int
)
