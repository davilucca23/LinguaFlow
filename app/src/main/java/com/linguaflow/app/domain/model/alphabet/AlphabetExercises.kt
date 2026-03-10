package com.linguaflow.app.domain.model.alphabet

import com.squareup.moshi.JsonClass

/**
 * Alphabet-spezifische Übungstypen für nicht-lateinische Schriftsysteme
 * Kyrillisch, Arabisch, Griechisch, Hebräisch, Japanisch etc.
 */

// =============================================================================
// BUCHSTABEN-ERKENNUNG
// =============================================================================

@JsonClass(generateAdapter = true)
data class LetterRecognitionExercise(
    val letter: String,
    val pronunciation: String,
    val latinEquivalent: String?,
    val audioUrl: String,
    val options: List<String>,
    val hint: String? = null,
    val isFalseFriend: Boolean = false
)

// =============================================================================
// AUDIO → BUCHSTABE
// =============================================================================

@JsonClass(generateAdapter = true)
data class SoundToLetterExercise(
    val audioUrl: String,
    val correctLetter: String,
    val options: List<String>,
    val pronunciation: String,
    val hint: String? = null
)

// =============================================================================
// BUCHSTABEN-ZUORDNUNG (Matching)
// =============================================================================

@JsonClass(generateAdapter = true)
data class LetterMatchingExercise(
    val pairs: List<LetterMatchPair>
)

@JsonClass(generateAdapter = true)
data class LetterMatchPair(
    val left: String,           // Kyrillisch
    val right: String,          // Lateinische Umschrift
    val leftAudioUrl: String?
)

// =============================================================================
// FALSCHE FREUNDE
// =============================================================================

@JsonClass(generateAdapter = true)
data class FalseFriendExercise(
    val letter: String,
    val looksLike: String,      // "Sieht aus wie B"
    val sounds: String,         // "Klingt wie W"
    val correctSound: String,
    val options: List<String>,
    val audioUrl: String,
    val mnemonic: String?       // Eselsbrücke
)

// =============================================================================
// WÖRTER LESEN
// =============================================================================

@JsonClass(generateAdapter = true)
data class WordReadingExercise(
    val word: String,
    val correctPronunciation: String,
    val options: List<String>,
    val audioUrl: String,
    val translation: String,
    val letterBreakdown: List<String>  // ["М=m", "А=a", ...]
)

// =============================================================================
// SCHREIB-ÜBUNG (optional - für Touch-Eingabe)
// =============================================================================

@JsonClass(generateAdapter = true)
data class LetterWritingExercise(
    val letter: String,
    val strokeOrder: List<StrokePath>?,  // Für Zeichenfolge
    val audioUrl: String,
    val latinEquivalent: String?,
    val hint: String?
)

@JsonClass(generateAdapter = true)
data class StrokePath(
    val points: List<StrokePoint>,
    val order: Int
)

@JsonClass(generateAdapter = true)
data class StrokePoint(
    val x: Float,
    val y: Float
)

// =============================================================================
// ALPHABET-PROGRESS
// =============================================================================

@JsonClass(generateAdapter = true)
data class AlphabetProgress(
    val scriptType: ScriptType,
    val totalLetters: Int,
    val masteredLetters: Int,
    val learningLetters: Int,
    val unseenLetters: Int,
    val falseFriendsMastered: Int,
    val totalFalseFriends: Int,
    val isCompleted: Boolean,
    val completionPercentage: Float
) {
    companion object {
        fun initial(scriptType: ScriptType, totalLetters: Int, falseFriends: Int = 0) = AlphabetProgress(
            scriptType = scriptType,
            totalLetters = totalLetters,
            masteredLetters = 0,
            learningLetters = 0,
            unseenLetters = totalLetters,
            falseFriendsMastered = 0,
            totalFalseFriends = falseFriends,
            isCompleted = false,
            completionPercentage = 0f
        )
    }
}

enum class ScriptType(val displayName: String, val totalLetters: Int) {
    CYRILLIC("Kyrillisch", 33),
    GREEK("Griechisch", 24),
    ARABIC("Arabisch", 28),
    HEBREW("Hebräisch", 22),
    HIRAGANA("Hiragana", 46),
    KATAKANA("Katakana", 46),
    HANGUL("Hangul", 40),
    DEVANAGARI("Devanagari", 47),
    THAI("Thai", 44)
}

// =============================================================================
// BUCHSTABEN-MASTERY
// =============================================================================

@JsonClass(generateAdapter = true)
data class LetterMastery(
    val letter: String,
    val scriptType: ScriptType,
    val timesCorrect: Int,
    val timesIncorrect: Int,
    val streak: Int,
    val masteryLevel: MasteryLevel,
    val lastPracticed: Long,
    val audioCorrect: Int,
    val writingCorrect: Int
) {
    val accuracy: Float
        get() = if (timesCorrect + timesIncorrect == 0) 0f
                else timesCorrect.toFloat() / (timesCorrect + timesIncorrect)
}

enum class MasteryLevel(val requiredCorrect: Int, val requiredStreak: Int) {
    UNSEEN(0, 0),
    LEARNING(1, 0),
    FAMILIAR(3, 2),
    PRACTICED(5, 3),
    MASTERED(8, 5)
}

// =============================================================================
// SCHRIFT-MODUL KONFIGURATION
// =============================================================================

@JsonClass(generateAdapter = true)
data class ScriptModuleConfig(
    val scriptType: ScriptType,
    val isRequired: Boolean,
    val unlockNextUnitAfterCompletion: Boolean,
    val minimumMasteryToUnlock: Float,  // 0.0 - 1.0
    val lessons: List<AlphabetLessonConfig>
)

@JsonClass(generateAdapter = true)
data class AlphabetLessonConfig(
    val lessonId: String,
    val title: String,
    val letters: List<String>,
    val includeFalseFriends: Boolean,
    val includeWordReading: Boolean
)
