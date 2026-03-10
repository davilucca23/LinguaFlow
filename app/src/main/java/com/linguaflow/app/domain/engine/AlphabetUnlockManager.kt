package com.linguaflow.app.domain.engine

import com.linguaflow.app.domain.model.alphabet.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Verwaltet die Freischaltlogik für Alphabet-/Schriftmodule
 * 
 * Sprachen mit nicht-lateinischen Alphabeten müssen erst das
 * Alphabet-Modul (Unit 0) abschließen, bevor der Hauptkurs freigeschaltet wird.
 */
@Singleton
class AlphabetUnlockManager @Inject constructor() {

    private val _scriptProgress = MutableStateFlow<Map<ScriptType, AlphabetProgress>>(emptyMap())
    val scriptProgress: StateFlow<Map<ScriptType, AlphabetProgress>> = _scriptProgress.asStateFlow()

    private val _letterMastery = MutableStateFlow<Map<String, LetterMastery>>(emptyMap())
    val letterMastery: StateFlow<Map<String, LetterMastery>> = _letterMastery.asStateFlow()

    /**
     * Prüft ob ein Kurs ein Schriftmodul benötigt
     */
    fun requiresScriptModule(languageCode: String): Boolean {
        return SCRIPT_REQUIRED_LANGUAGES.containsKey(languageCode)
    }

    /**
     * Gibt den Schrifttyp für eine Sprache zurück
     */
    fun getScriptType(languageCode: String): ScriptType? {
        return SCRIPT_REQUIRED_LANGUAGES[languageCode]
    }

    /**
     * Prüft ob das Schriftmodul für eine Sprache abgeschlossen ist
     */
    fun isScriptModuleCompleted(languageCode: String): Boolean {
        val scriptType = SCRIPT_REQUIRED_LANGUAGES[languageCode] ?: return true
        val progress = _scriptProgress.value[scriptType] ?: return false
        return progress.isCompleted
    }

    /**
     * Prüft ob eine Unit freigeschaltet ist
     * Unit 0 (Alphabet) ist immer freigeschaltet
     * Weitere Units nur wenn das Alphabet-Modul abgeschlossen ist
     */
    fun isUnitUnlocked(
        languageCode: String,
        unitOrder: Int,
        completedUnitIds: Set<String>
    ): UnitUnlockResult {
        // Unit 0 (Alphabet) ist immer freigeschaltet
        if (unitOrder == 0) {
            return UnitUnlockResult.Unlocked
        }

        // Prüfe ob Sprache ein Schriftmodul benötigt
        if (!requiresScriptModule(languageCode)) {
            return UnitUnlockResult.Unlocked
        }

        // Prüfe ob das Alphabet-Modul abgeschlossen ist
        val isAlphabetCompleted = isScriptModuleCompleted(languageCode)
        
        return if (isAlphabetCompleted) {
            UnitUnlockResult.Unlocked
        } else {
            val scriptType = getScriptType(languageCode) ?: ScriptType.CYRILLIC
            val progress = _scriptProgress.value[scriptType]
            UnitUnlockResult.LockedByAlphabet(
                scriptType = scriptType,
                currentProgress = progress?.completionPercentage ?: 0f,
                requiredProgress = UNLOCK_THRESHOLD
            )
        }
    }

    /**
     * Initialisiert den Fortschritt für einen Schrifttyp
     */
    fun initializeScriptProgress(scriptType: ScriptType, falseFriendsCount: Int = 0) {
        val current = _scriptProgress.value.toMutableMap()
        if (!current.containsKey(scriptType)) {
            current[scriptType] = AlphabetProgress.initial(
                scriptType = scriptType,
                totalLetters = scriptType.totalLetters,
                falseFriends = falseFriendsCount
            )
            _scriptProgress.value = current
        }
    }

    /**
     * Aktualisiert die Meisterschaft eines Buchstabens nach einer Übung
     */
    fun updateLetterMastery(
        letter: String,
        scriptType: ScriptType,
        wasCorrect: Boolean,
        exerciseType: AlphabetExerciseType
    ) {
        val key = "${scriptType.name}_$letter"
        val current = _letterMastery.value.toMutableMap()
        val existing = current[key]

        val updated = if (existing != null) {
            existing.copy(
                timesCorrect = existing.timesCorrect + if (wasCorrect) 1 else 0,
                timesIncorrect = existing.timesIncorrect + if (!wasCorrect) 1 else 0,
                streak = if (wasCorrect) existing.streak + 1 else 0,
                masteryLevel = calculateMasteryLevel(
                    timesCorrect = existing.timesCorrect + if (wasCorrect) 1 else 0,
                    streak = if (wasCorrect) existing.streak + 1 else 0
                ),
                lastPracticed = System.currentTimeMillis(),
                audioCorrect = existing.audioCorrect + if (wasCorrect && exerciseType == AlphabetExerciseType.AUDIO) 1 else 0,
                writingCorrect = existing.writingCorrect + if (wasCorrect && exerciseType == AlphabetExerciseType.WRITING) 1 else 0
            )
        } else {
            LetterMastery(
                letter = letter,
                scriptType = scriptType,
                timesCorrect = if (wasCorrect) 1 else 0,
                timesIncorrect = if (!wasCorrect) 1 else 0,
                streak = if (wasCorrect) 1 else 0,
                masteryLevel = if (wasCorrect) MasteryLevel.LEARNING else MasteryLevel.UNSEEN,
                lastPracticed = System.currentTimeMillis(),
                audioCorrect = if (wasCorrect && exerciseType == AlphabetExerciseType.AUDIO) 1 else 0,
                writingCorrect = if (wasCorrect && exerciseType == AlphabetExerciseType.WRITING) 1 else 0
            )
        }

        current[key] = updated
        _letterMastery.value = current

        // Aktualisiere den Gesamtfortschritt
        updateOverallProgress(scriptType)
    }

    /**
     * Berechnet den MasteryLevel basierend auf Korrektheit und Streak
     */
    private fun calculateMasteryLevel(timesCorrect: Int, streak: Int): MasteryLevel {
        return when {
            timesCorrect >= MasteryLevel.MASTERED.requiredCorrect && 
                streak >= MasteryLevel.MASTERED.requiredStreak -> MasteryLevel.MASTERED
            timesCorrect >= MasteryLevel.PRACTICED.requiredCorrect && 
                streak >= MasteryLevel.PRACTICED.requiredStreak -> MasteryLevel.PRACTICED
            timesCorrect >= MasteryLevel.FAMILIAR.requiredCorrect && 
                streak >= MasteryLevel.FAMILIAR.requiredStreak -> MasteryLevel.FAMILIAR
            timesCorrect >= MasteryLevel.LEARNING.requiredCorrect -> MasteryLevel.LEARNING
            else -> MasteryLevel.UNSEEN
        }
    }

    /**
     * Aktualisiert den Gesamtfortschritt für einen Schrifttyp
     */
    private fun updateOverallProgress(scriptType: ScriptType) {
        val letterMasteries = _letterMastery.value.values
            .filter { it.scriptType == scriptType }

        val masteredCount = letterMasteries.count { it.masteryLevel == MasteryLevel.MASTERED }
        val learningCount = letterMasteries.count { 
            it.masteryLevel != MasteryLevel.MASTERED && it.masteryLevel != MasteryLevel.UNSEEN 
        }
        val unseenCount = scriptType.totalLetters - masteredCount - learningCount

        val completionPercentage = masteredCount.toFloat() / scriptType.totalLetters
        val isCompleted = completionPercentage >= UNLOCK_THRESHOLD

        val current = _scriptProgress.value.toMutableMap()
        val existingProgress = current[scriptType] ?: AlphabetProgress.initial(
            scriptType,
            scriptType.totalLetters
        )

        current[scriptType] = existingProgress.copy(
            masteredLetters = masteredCount,
            learningLetters = learningCount,
            unseenLetters = unseenCount,
            completionPercentage = completionPercentage,
            isCompleted = isCompleted
        )
        _scriptProgress.value = current
    }

    /**
     * Gibt die Buchstaben zurück, die am meisten Übung brauchen
     */
    fun getWeakestLetters(scriptType: ScriptType, limit: Int = 5): List<LetterMastery> {
        return _letterMastery.value.values
            .filter { it.scriptType == scriptType }
            .sortedWith(
                compareBy(
                    { it.masteryLevel.ordinal },
                    { it.accuracy },
                    { it.lastPracticed }
                )
            )
            .take(limit)
    }

    /**
     * Gibt empfohlene Übungen basierend auf dem Fortschritt zurück
     */
    fun getRecommendedExercises(scriptType: ScriptType): List<RecommendedExercise> {
        val weak = getWeakestLetters(scriptType, 3)
        val recommendations = mutableListOf<RecommendedExercise>()

        weak.forEach { mastery ->
            when {
                mastery.audioCorrect < 3 -> {
                    recommendations.add(
                        RecommendedExercise(
                            letter = mastery.letter,
                            exerciseType = AlphabetExerciseType.AUDIO,
                            reason = "Audio-Erkennung üben"
                        )
                    )
                }
                mastery.writingCorrect < 2 -> {
                    recommendations.add(
                        RecommendedExercise(
                            letter = mastery.letter,
                            exerciseType = AlphabetExerciseType.WRITING,
                            reason = "Schreiben üben"
                        )
                    )
                }
                mastery.streak < 3 -> {
                    recommendations.add(
                        RecommendedExercise(
                            letter = mastery.letter,
                            exerciseType = AlphabetExerciseType.RECOGNITION,
                            reason = "Wiederholen für besseren Streak"
                        )
                    )
                }
            }
        }

        return recommendations
    }

    companion object {
        /**
         * Sprachen die ein Schriftmodul benötigen
         */
        val SCRIPT_REQUIRED_LANGUAGES = mapOf(
            "ru" to ScriptType.CYRILLIC,      // Russisch
            "uk" to ScriptType.CYRILLIC,      // Ukrainisch
            "bg" to ScriptType.CYRILLIC,      // Bulgarisch
            "sr" to ScriptType.CYRILLIC,      // Serbisch (kyrillisch)
            "el" to ScriptType.GREEK,         // Griechisch
            "ar" to ScriptType.ARABIC,        // Arabisch
            "fa" to ScriptType.ARABIC,        // Persisch
            "he" to ScriptType.HEBREW,        // Hebräisch
            "yi" to ScriptType.HEBREW,        // Jiddisch
            "ja" to ScriptType.HIRAGANA,      // Japanisch (+ Katakana, Kanji)
            "ko" to ScriptType.HANGUL,        // Koreanisch
            "hi" to ScriptType.DEVANAGARI,    // Hindi
            "sa" to ScriptType.DEVANAGARI,    // Sanskrit
            "th" to ScriptType.THAI           // Thai
        )

        /**
         * Mindestfortschritt um den Hauptkurs freizuschalten (80%)
         */
        const val UNLOCK_THRESHOLD = 0.8f
    }
}

/**
 * Ergebnis der Unit-Freischaltprüfung
 */
sealed class UnitUnlockResult {
    object Unlocked : UnitUnlockResult()
    
    data class LockedByAlphabet(
        val scriptType: ScriptType,
        val currentProgress: Float,
        val requiredProgress: Float
    ) : UnitUnlockResult() {
        val progressPercentage: Int
            get() = (currentProgress * 100).toInt()
        
        val requiredPercentage: Int
            get() = (requiredProgress * 100).toInt()
    }
    
    data class LockedByPreviousUnit(
        val previousUnitId: String,
        val previousUnitTitle: String
    ) : UnitUnlockResult()
}

/**
 * Typ der Alphabet-Übung
 */
enum class AlphabetExerciseType {
    RECOGNITION,   // Buchstabe erkennen
    AUDIO,         // Audio → Buchstabe
    WRITING,       // Buchstabe schreiben
    MATCHING,      // Zuordnung
    WORD_READING   // Wörter lesen
}

/**
 * Empfohlene Übung
 */
data class RecommendedExercise(
    val letter: String,
    val exerciseType: AlphabetExerciseType,
    val reason: String
)

/**
 * Kyrillische Buchstaben-Referenz für Russisch
 */
object CyrillicAlphabet {
    val ALL_LETTERS = listOf(
        "А", "Б", "В", "Г", "Д", "Е", "Ё", "Ж", "З", "И", "Й",
        "К", "Л", "М", "Н", "О", "П", "Р", "С", "Т", "У", "Ф",
        "Х", "Ц", "Ч", "Ш", "Щ", "Ъ", "Ы", "Ь", "Э", "Ю", "Я"
    )

    /**
     * "Falsche Freunde" - sehen lateinisch aus, klingen aber anders
     */
    val FALSE_FRIENDS = mapOf(
        "В" to Pair("B", "W/V"),    // sieht aus wie B, klingt wie W
        "Е" to Pair("E", "JE"),     // sieht aus wie E, klingt wie JE
        "Н" to Pair("H", "N"),      // sieht aus wie H, klingt wie N
        "Р" to Pair("P", "R"),      // sieht aus wie P, klingt wie R
        "С" to Pair("C", "S"),      // sieht aus wie C, klingt wie S
        "У" to Pair("Y", "U"),      // sieht aus wie Y, klingt wie U
        "Х" to Pair("X", "CH")      // sieht aus wie X, klingt wie CH
    )

    /**
     * Buchstaben gruppiert nach Lektion
     */
    val LESSON_GROUPS = mapOf(
        "А-Й" to listOf("А", "Б", "В", "Г", "Д", "Е", "Ё", "Ж", "З", "И", "Й"),
        "К-Ф" to listOf("К", "Л", "М", "Н", "О", "П", "Р", "С", "Т", "У", "Ф"),
        "Х-Я" to listOf("Х", "Ц", "Ч", "Ш", "Щ", "Ъ", "Ы", "Ь", "Э", "Ю", "Я")
    )

    /**
     * Vokale
     */
    val VOWELS = listOf("А", "Е", "Ё", "И", "О", "У", "Ы", "Э", "Ю", "Я")

    /**
     * Konsonanten
     */
    val CONSONANTS = listOf(
        "Б", "В", "Г", "Д", "Ж", "З", "Й", "К", "Л", "М",
        "Н", "П", "Р", "С", "Т", "Ф", "Х", "Ц", "Ч", "Ш", "Щ"
    )

    /**
     * Zeichen (kein eigener Laut)
     */
    val SIGNS = listOf("Ъ", "Ь")  // Härte- und Weichheitszeichen
}
