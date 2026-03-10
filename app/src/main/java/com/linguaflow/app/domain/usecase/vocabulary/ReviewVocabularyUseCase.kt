package com.linguaflow.app.domain.usecase.vocabulary

import com.linguaflow.app.domain.model.ReviewQuality
import com.linguaflow.app.domain.model.SrsData
import com.linguaflow.app.domain.repository.VocabularyRepository
import com.linguaflow.app.util.Result
import java.time.LocalDateTime
import javax.inject.Inject
import kotlin.math.max

/**
 * Use case to review vocabulary using SM-2 spaced repetition algorithm.
 */
class ReviewVocabularyUseCase @Inject constructor(
    private val vocabularyRepository: VocabularyRepository
) {
    suspend operator fun invoke(
        vocabularyId: String,
        quality: ReviewQuality
    ): Result<Unit> {
        return vocabularyRepository.reviewVocabulary(vocabularyId, quality)
    }

    companion object {
        /**
         * Calculate new SRS data based on SM-2 algorithm.
         */
        fun calculateNewSrsData(
            currentData: SrsData,
            quality: ReviewQuality
        ): SrsData {
            val q = quality.value

            // If response quality is less than 2 (failed), reset repetitions
            if (q < 2) {
                return SrsData(
                    interval = 1,
                    repetitions = 0,
                    easeFactor = max(1.3f, currentData.easeFactor - 0.2f),
                    nextReviewDate = LocalDateTime.now().plusDays(1),
                    lastReviewDate = LocalDateTime.now(),
                    masteryLevel = com.linguaflow.app.domain.model.MasteryLevel.fromRepetitions(0)
                )
            }

            // Calculate new ease factor
            val newEaseFactor = max(
                1.3f,
                currentData.easeFactor + (0.1f - (4 - q) * (0.08f + (4 - q) * 0.02f))
            )

            // Calculate new interval
            val newInterval = when {
                currentData.repetitions == 0 -> 1
                currentData.repetitions == 1 -> 6
                else -> (currentData.interval * newEaseFactor).toInt()
            }

            val newRepetitions = currentData.repetitions + 1

            return SrsData(
                interval = newInterval,
                repetitions = newRepetitions,
                easeFactor = newEaseFactor,
                nextReviewDate = LocalDateTime.now().plusDays(newInterval.toLong()),
                lastReviewDate = LocalDateTime.now(),
                masteryLevel = com.linguaflow.app.domain.model.MasteryLevel.fromRepetitions(newRepetitions)
            )
        }
    }
}
