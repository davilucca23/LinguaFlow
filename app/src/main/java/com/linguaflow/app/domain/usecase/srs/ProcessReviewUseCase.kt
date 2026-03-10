package com.linguaflow.app.domain.usecase.srs

import com.linguaflow.app.domain.engine.SpacedRepetitionEngine
import com.linguaflow.app.domain.model.ReviewQuality
import com.linguaflow.app.domain.model.Vocabulary
import com.linguaflow.app.domain.repository.VocabularyRepository
import com.linguaflow.app.util.Result
import javax.inject.Inject

/**
 * UseCase for processing a vocabulary review using the SM-2 algorithm.
 * Updates the vocabulary's SRS data and persists it to the repository.
 */
class ProcessReviewUseCase @Inject constructor(
    private val srsEngine: SpacedRepetitionEngine,
    private val vocabularyRepository: VocabularyRepository
) {
    /**
     * Process a review for a vocabulary item.
     * 
     * @param vocabulary The vocabulary item being reviewed
     * @param quality The quality of the user's response
     * @return Result containing the updated vocabulary or an error
     */
    suspend operator fun invoke(
        vocabulary: Vocabulary,
        quality: ReviewQuality
    ): Result<Vocabulary> {
        return try {
            // Calculate new SRS data
            val updatedVocabulary = srsEngine.reviewVocabulary(vocabulary, quality)
            
            // Persist to repository
            vocabularyRepository.updateVocabulary(updatedVocabulary)
            
            Result.Success(updatedVocabulary)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Process multiple reviews at once (for batch operations).
     */
    suspend fun processAll(
        reviews: List<Pair<Vocabulary, ReviewQuality>>
    ): Result<List<Vocabulary>> {
        return try {
            val updatedItems = reviews.map { (vocab, quality) ->
                srsEngine.reviewVocabulary(vocab, quality)
            }
            
            // Batch update
            vocabularyRepository.updateVocabularies(updatedItems)
            
            Result.Success(updatedItems)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
