package com.linguaflow.app.domain.model

import java.time.LocalDateTime

/**
 * Domain model for vocabulary words with SRS (Spaced Repetition System) data.
 */
data class Vocabulary(
    val id: String,
    val word: String,
    val translation: String,
    val language: Language,
    val targetLanguage: Language,
    val pronunciation: String?,
    val phoneticTranscription: String?,
    val audioUrl: String?,
    val imageUrl: String?,
    val partOfSpeech: PartOfSpeech,
    val exampleSentence: String?,
    val exampleTranslation: String?,
    val tags: List<String>,
    val srsData: SrsData,
    val createdAt: LocalDateTime,
    val isFavorite: Boolean
)

/**
 * Parts of speech for vocabulary words.
 */
enum class PartOfSpeech(val displayName: String, val abbreviation: String) {
    NOUN("Noun", "n."),
    VERB("Verb", "v."),
    ADJECTIVE("Adjective", "adj."),
    ADVERB("Adverb", "adv."),
    PRONOUN("Pronoun", "pron."),
    PREPOSITION("Preposition", "prep."),
    CONJUNCTION("Conjunction", "conj."),
    INTERJECTION("Interjection", "interj."),
    ARTICLE("Article", "art."),
    PHRASE("Phrase", "phr."),
    IDIOM("Idiom", "idiom"),
    OTHER("Other", "")
}

/**
 * Spaced Repetition System data for vocabulary learning.
 * Uses SM-2 algorithm principles.
 */
data class SrsData(
    val interval: Int, // Days until next review
    val repetitions: Int, // Successful repetitions in a row
    val easeFactor: Float, // Difficulty factor (default 2.5)
    val nextReviewDate: LocalDateTime,
    val lastReviewDate: LocalDateTime?,
    val masteryLevel: MasteryLevel
)

/**
 * Mastery levels for vocabulary.
 */
enum class MasteryLevel(
    val displayName: String,
    val color: Long, // ARGB color
    val minRepetitions: Int
) {
    NEW("New", 0xFF9E9E9E, 0),
    LEARNING("Learning", 0xFFFF9800, 1),
    REVIEWING("Reviewing", 0xFF2196F3, 3),
    FAMILIAR("Familiar", 0xFF4CAF50, 5),
    MASTERED("Mastered", 0xFF9C27B0, 8);

    companion object {
        fun fromRepetitions(repetitions: Int): MasteryLevel {
            return entries.sortedByDescending { it.minRepetitions }
                .first { repetitions >= it.minRepetitions }
        }
    }
}

/**
 * User's response quality for SRS calculations.
 */
enum class ReviewQuality(val value: Int) {
    FORGOT(0), // Complete blackout
    HARD(1), // Incorrect but remembered after seeing answer
    GOOD(2), // Correct with difficulty
    EASY(3), // Correct with ease
    PERFECT(4); // Instant recall

    companion object {
        fun fromValue(value: Int): ReviewQuality = entries.find { it.value == value } ?: GOOD
    }
}
