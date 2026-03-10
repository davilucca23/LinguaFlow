package com.linguaflow.app.domain.repository

import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.MasteryLevel
import com.linguaflow.app.domain.model.ReviewQuality
import com.linguaflow.app.domain.model.Vocabulary
import com.linguaflow.app.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for vocabulary and SRS operations.
 */
interface VocabularyRepository {

    /**
     * Get all vocabulary for a language.
     */
    fun getVocabulary(language: Language): Flow<List<Vocabulary>>

    /**
     * Get vocabulary due for review (SRS).
     */
    fun getVocabularyDueForReview(language: Language): Flow<List<Vocabulary>>

    /**
     * Get vocabulary by mastery level.
     */
    fun getVocabularyByMasteryLevel(
        language: Language,
        masteryLevel: MasteryLevel
    ): Flow<List<Vocabulary>>

    /**
     * Get favorite vocabulary.
     */
    fun getFavoriteVocabulary(): Flow<List<Vocabulary>>

    /**
     * Search vocabulary.
     */
    fun searchVocabulary(query: String): Flow<List<Vocabulary>>

    /**
     * Get a specific vocabulary item.
     */
    fun getVocabularyById(id: String): Flow<Vocabulary?>

    /**
     * Add vocabulary from a lesson.
     */
    suspend fun addVocabulary(vocabulary: Vocabulary): Result<Unit>

    /**
     * Add multiple vocabulary items.
     */
    suspend fun addVocabularyBatch(vocabularyList: List<Vocabulary>): Result<Unit>

    /**
     * Review vocabulary and update SRS data.
     */
    suspend fun reviewVocabulary(
        vocabularyId: String,
        quality: ReviewQuality
    ): Result<Unit>

    /**
     * Toggle favorite status.
     */
    suspend fun toggleFavorite(vocabularyId: String): Result<Unit>

    /**
     * Delete vocabulary.
     */
    suspend fun deleteVocabulary(vocabularyId: String): Result<Unit>

    /**
     * Get vocabulary count statistics.
     */
    fun getVocabularyStats(language: Language): Flow<VocabularyStats>

    /**
     * Get all vocabulary for the current user (across all languages).
     */
    fun getAllUserVocabulary(): Flow<List<Vocabulary>>

    /**
     * Update a single vocabulary item (for SRS updates).
     */
    suspend fun updateVocabulary(vocabulary: Vocabulary): Result<Unit>

    /**
     * Update multiple vocabulary items (for batch SRS updates).
     */
    suspend fun updateVocabularies(vocabularies: List<Vocabulary>): Result<Unit>
}

/**
 * Statistics about user's vocabulary.
 */
data class VocabularyStats(
    val totalCount: Int,
    val newCount: Int,
    val learningCount: Int,
    val reviewingCount: Int,
    val masteredCount: Int,
    val dueForReviewCount: Int
)
