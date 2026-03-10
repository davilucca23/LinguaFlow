package com.linguaflow.app.domain.engine

import com.linguaflow.app.domain.model.MasteryLevel
import com.linguaflow.app.domain.model.ReviewQuality
import com.linguaflow.app.domain.model.SrsData
import com.linguaflow.app.domain.model.Vocabulary
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

/**
 * Spaced Repetition Engine implementing the SM-2 (SuperMemo 2) algorithm.
 * 
 * The SM-2 algorithm optimizes learning by scheduling reviews based on:
 * - Ease Factor (EF): How easy the card is for the user (2.5 default)
 * - Interval: Days until next review
 * - Repetitions: Number of successful recalls
 * 
 * Key formula: 
 * interval(n) = interval(n-1) * EF
 * EF' = EF + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
 * where q is the quality of response (0-5 scale, mapped from ReviewQuality)
 * 
 * @see <a href="https://www.supermemo.com/en/archives1990-2015/english/ol/sm2">SM-2 Algorithm</a>
 */
@Singleton
class SpacedRepetitionEngine @Inject constructor() {

    companion object {
        // SM-2 algorithm constants
        private const val DEFAULT_EASE_FACTOR = 2.5f
        private const val MIN_EASE_FACTOR = 1.3f
        private const val MAX_EASE_FACTOR = 3.0f
        
        // Initial intervals
        private const val FIRST_INTERVAL = 1 // 1 day
        private const val SECOND_INTERVAL = 6 // 6 days
        
        // Card selection limits
        private const val MAX_NEW_CARDS_PER_DAY = 20
        private const val MAX_REVIEW_CARDS_PER_DAY = 100
    }

    /**
     * Process a vocabulary review and calculate the next review date.
     * 
     * @param vocabulary The vocabulary item being reviewed
     * @param quality The quality of the user's response
     * @return Updated SrsData with new interval and next review date
     */
    fun processReview(vocabulary: Vocabulary, quality: ReviewQuality): SrsData {
        val oldSrs = vocabulary.srsData
        val qualityScore = mapQualityToSm2Score(quality)
        
        return if (qualityScore < 3) {
            // Failed recall - reset to learning
            handleFailedRecall(oldSrs)
        } else {
            // Successful recall - advance to next interval
            handleSuccessfulRecall(oldSrs, qualityScore)
        }
    }

    /**
     * Process a review and return an updated Vocabulary object.
     */
    fun reviewVocabulary(vocabulary: Vocabulary, quality: ReviewQuality): Vocabulary {
        val newSrsData = processReview(vocabulary, quality)
        return vocabulary.copy(srsData = newSrsData)
    }

    /**
     * Map ReviewQuality enum to SM-2 scale (0-5).
     */
    private fun mapQualityToSm2Score(quality: ReviewQuality): Int {
        return when (quality) {
            ReviewQuality.FORGOT -> 0
            ReviewQuality.HARD -> 2
            ReviewQuality.GOOD -> 3
            ReviewQuality.EASY -> 4
            ReviewQuality.PERFECT -> 5
        }
    }

    /**
     * Handle a failed recall - reset repetitions and set short interval.
     */
    private fun handleFailedRecall(oldSrs: SrsData): SrsData {
        // Calculate new ease factor (penalized)
        val newEaseFactor = max(MIN_EASE_FACTOR, oldSrs.easeFactor - 0.2f)
        
        return SrsData(
            interval = FIRST_INTERVAL,
            repetitions = 0,
            easeFactor = newEaseFactor,
            nextReviewDate = LocalDateTime.now().plusDays(1),
            lastReviewDate = LocalDateTime.now(),
            masteryLevel = MasteryLevel.LEARNING
        )
    }

    /**
     * Handle a successful recall - increase interval based on SM-2.
     */
    private fun handleSuccessfulRecall(oldSrs: SrsData, qualityScore: Int): SrsData {
        val newRepetitions = oldSrs.repetitions + 1
        
        // Calculate new interval
        val newInterval = when (newRepetitions) {
            1 -> FIRST_INTERVAL
            2 -> SECOND_INTERVAL
            else -> (oldSrs.interval * oldSrs.easeFactor).toInt()
        }
        
        // Calculate new ease factor using SM-2 formula
        val newEaseFactor = calculateNewEaseFactor(oldSrs.easeFactor, qualityScore)
        
        // Determine new mastery level
        val newMasteryLevel = MasteryLevel.fromRepetitions(newRepetitions)
        
        return SrsData(
            interval = newInterval,
            repetitions = newRepetitions,
            easeFactor = newEaseFactor,
            nextReviewDate = LocalDateTime.now().plusDays(newInterval.toLong()),
            lastReviewDate = LocalDateTime.now(),
            masteryLevel = newMasteryLevel
        )
    }

    /**
     * Calculate new ease factor using SM-2 formula.
     * EF' = EF + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
     */
    private fun calculateNewEaseFactor(oldEf: Float, qualityScore: Int): Float {
        val delta = 0.1f - (5 - qualityScore) * (0.08f + (5 - qualityScore) * 0.02f)
        val newEf = oldEf + delta
        
        return newEf.coerceIn(MIN_EASE_FACTOR, MAX_EASE_FACTOR)
    }

    /**
     * Get vocabulary cards due for review today.
     */
    fun getDueCards(
        allCards: List<Vocabulary>,
        maxCards: Int = MAX_REVIEW_CARDS_PER_DAY
    ): List<Vocabulary> {
        val now = LocalDateTime.now()
        
        return allCards
            .filter { it.srsData.nextReviewDate <= now }
            .sortedBy { it.srsData.nextReviewDate }
            .take(maxCards)
    }

    /**
     * Get new cards that haven't been reviewed yet.
     */
    fun getNewCards(
        allCards: List<Vocabulary>,
        maxCards: Int = MAX_NEW_CARDS_PER_DAY
    ): List<Vocabulary> {
        return allCards
            .filter { it.srsData.repetitions == 0 && it.srsData.masteryLevel == MasteryLevel.NEW }
            .take(maxCards)
    }

    /**
     * Get cards that need to be learned (failed recently).
     */
    fun getLearningCards(allCards: List<Vocabulary>): List<Vocabulary> {
        return allCards
            .filter { it.srsData.masteryLevel == MasteryLevel.LEARNING }
            .sortedBy { it.srsData.nextReviewDate }
    }

    /**
     * Create an optimal study session by mixing new, learning, and review cards.
     */
    fun createStudySession(
        allCards: List<Vocabulary>,
        maxCards: Int = 20
    ): StudySession {
        val dueCards = getDueCards(allCards)
        val learningCards = getLearningCards(allCards)
        val newCards = getNewCards(allCards)
        
        // Priority: Learning > Due > New
        val selectedCards = mutableListOf<Vocabulary>()
        
        // Add learning cards first (failed cards need immediate attention)
        selectedCards.addAll(learningCards.take(maxCards / 3))
        
        // Add due cards
        val remainingSlots = maxCards - selectedCards.size
        selectedCards.addAll(dueCards.filter { it !in selectedCards }.take(remainingSlots / 2))
        
        // Fill rest with new cards
        val finalRemainingSlots = maxCards - selectedCards.size
        selectedCards.addAll(newCards.take(finalRemainingSlots))
        
        return StudySession(
            cards = selectedCards.shuffled(),
            newCardsCount = selectedCards.count { it.srsData.masteryLevel == MasteryLevel.NEW },
            reviewCardsCount = selectedCards.count { 
                it.srsData.masteryLevel != MasteryLevel.NEW && 
                it.srsData.masteryLevel != MasteryLevel.LEARNING 
            },
            learningCardsCount = selectedCards.count { it.srsData.masteryLevel == MasteryLevel.LEARNING }
        )
    }

    /**
     * Calculate statistics for a vocabulary collection.
     */
    fun calculateStats(cards: List<Vocabulary>): SrsStats {
        val now = LocalDateTime.now()
        
        return SrsStats(
            totalCards = cards.size,
            newCards = cards.count { it.srsData.masteryLevel == MasteryLevel.NEW },
            learningCards = cards.count { it.srsData.masteryLevel == MasteryLevel.LEARNING },
            reviewingCards = cards.count { it.srsData.masteryLevel == MasteryLevel.REVIEWING },
            familiarCards = cards.count { it.srsData.masteryLevel == MasteryLevel.FAMILIAR },
            masteredCards = cards.count { it.srsData.masteryLevel == MasteryLevel.MASTERED },
            dueToday = cards.count { it.srsData.nextReviewDate <= now },
            averageEaseFactor = cards.map { it.srsData.easeFactor }.average().toFloat(),
            retentionRate = calculateRetentionRate(cards)
        )
    }

    /**
     * Estimate retention rate based on mastery distribution.
     * Cards with higher mastery levels contribute more to retention.
     */
    private fun calculateRetentionRate(cards: List<Vocabulary>): Float {
        if (cards.isEmpty()) return 0f
        
        val totalScore = cards.sumOf { card ->
            when (card.srsData.masteryLevel) {
                MasteryLevel.NEW -> 0
                MasteryLevel.LEARNING -> 1
                MasteryLevel.REVIEWING -> 2
                MasteryLevel.FAMILIAR -> 3
                MasteryLevel.MASTERED -> 4
            } as Int
        }
        
        val maxPossibleScore = cards.size * 4
        return (totalScore.toFloat() / maxPossibleScore) * 100f
    }

    /**
     * Create initial SRS data for a new vocabulary item.
     */
    fun createInitialSrsData(): SrsData {
        return SrsData(
            interval = 0,
            repetitions = 0,
            easeFactor = DEFAULT_EASE_FACTOR,
            nextReviewDate = LocalDateTime.now(),
            lastReviewDate = null,
            masteryLevel = MasteryLevel.NEW
        )
    }

    /**
     * Predict upcoming review load for the next days.
     */
    fun predictReviewLoad(
        cards: List<Vocabulary>,
        daysAhead: Int = 7
    ): Map<Int, Int> {
        val now = LocalDateTime.now()
        val predictions = mutableMapOf<Int, Int>()
        
        for (day in 0 until daysAhead) {
            val targetDate = now.plusDays(day.toLong()).toLocalDate()
            val cardsOnDay = cards.count { 
                it.srsData.nextReviewDate.toLocalDate() == targetDate 
            }
            predictions[day] = cardsOnDay
        }
        
        return predictions
    }
}

/**
 * A study session containing cards to review.
 */
data class StudySession(
    val cards: List<Vocabulary>,
    val newCardsCount: Int,
    val reviewCardsCount: Int,
    val learningCardsCount: Int
) {
    val totalCards: Int get() = cards.size
    val isEmpty: Boolean get() = cards.isEmpty()
}

/**
 * Statistics about a vocabulary collection's SRS state.
 */
data class SrsStats(
    val totalCards: Int,
    val newCards: Int,
    val learningCards: Int,
    val reviewingCards: Int,
    val familiarCards: Int,
    val masteredCards: Int,
    val dueToday: Int,
    val averageEaseFactor: Float,
    val retentionRate: Float
) {
    val learnedCards: Int get() = familiarCards + masteredCards
    val learnedPercentage: Float get() = if (totalCards > 0) {
        (learnedCards.toFloat() / totalCards) * 100f
    } else 0f
}
