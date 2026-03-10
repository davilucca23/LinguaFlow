package com.linguaflow.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.linguaflow.app.data.local.entity.VocabularyEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

/**
 * Data Access Object for Vocabulary operations.
 */
@Dao
interface VocabularyDao {

    @Query("SELECT * FROM vocabulary WHERE languageCode = :languageCode ORDER BY createdAt DESC")
    fun getVocabulary(languageCode: String): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE languageCode = :languageCode AND srsNextReviewDate <= :now ORDER BY srsNextReviewDate ASC")
    fun getVocabularyDueForReview(languageCode: String, now: LocalDateTime): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE languageCode = :languageCode AND masteryLevel = :masteryLevel")
    fun getVocabularyByMasteryLevel(languageCode: String, masteryLevel: String): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteVocabulary(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE word LIKE '%' || :query || '%' OR translation LIKE '%' || :query || '%'")
    fun searchVocabulary(query: String): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE id = :id")
    fun getVocabularyById(id: String): Flow<VocabularyEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabulary(vocabulary: VocabularyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabularyBatch(vocabularyList: List<VocabularyEntity>)

    @Update
    suspend fun updateVocabulary(vocabulary: VocabularyEntity)

    @Query("UPDATE vocabulary SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)

    @Query("DELETE FROM vocabulary WHERE id = :id")
    suspend fun deleteVocabulary(id: String)

    @Query("""
        UPDATE vocabulary SET 
            srsInterval = :interval,
            srsRepetitions = :repetitions,
            srsEaseFactor = :easeFactor,
            srsNextReviewDate = :nextReviewDate,
            srsLastReviewDate = :lastReviewDate,
            masteryLevel = :masteryLevel
        WHERE id = :id
    """)
    suspend fun updateSrsData(
        id: String,
        interval: Int,
        repetitions: Int,
        easeFactor: Float,
        nextReviewDate: LocalDateTime,
        lastReviewDate: LocalDateTime,
        masteryLevel: String
    )

    // Statistics
    @Query("SELECT COUNT(*) FROM vocabulary WHERE languageCode = :languageCode")
    fun getTotalCount(languageCode: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocabulary WHERE languageCode = :languageCode AND masteryLevel = 'NEW'")
    fun getNewCount(languageCode: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocabulary WHERE languageCode = :languageCode AND masteryLevel = 'LEARNING'")
    fun getLearningCount(languageCode: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocabulary WHERE languageCode = :languageCode AND masteryLevel = 'MASTERED'")
    fun getMasteredCount(languageCode: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocabulary WHERE languageCode = :languageCode AND srsNextReviewDate <= :now")
    fun getDueForReviewCount(languageCode: String, now: LocalDateTime): Flow<Int>

    @Query("SELECT * FROM vocabulary ORDER BY createdAt DESC")
    fun getAllVocabulary(): Flow<List<VocabularyEntity>>

    @Update
    suspend fun updateVocabularies(vocabularies: List<VocabularyEntity>)
}
