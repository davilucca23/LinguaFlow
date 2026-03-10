package com.linguaflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

/**
 * Room entity for Vocabulary with SRS data.
 */
@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey
    val id: String,
    val word: String,
    val translation: String,
    val languageCode: String,
    val targetLanguageCode: String,
    val pronunciation: String?,
    val phoneticTranscription: String?,
    val audioUrl: String?,
    val imageUrl: String?,
    val partOfSpeech: String,
    val exampleSentence: String?,
    val exampleTranslation: String?,
    val tags: List<String>,
    // SRS data
    val srsInterval: Int,
    val srsRepetitions: Int,
    val srsEaseFactor: Float,
    val srsNextReviewDate: LocalDateTime,
    val srsLastReviewDate: LocalDateTime?,
    val masteryLevel: String,
    // Metadata
    val createdAt: LocalDateTime,
    val isFavorite: Boolean
)
