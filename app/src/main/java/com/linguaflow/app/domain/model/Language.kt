package com.linguaflow.app.domain.model

/**
 * Supported languages in the app.
 */
enum class Language(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val flagEmoji: String
) {
    GERMAN("de", "German", "Deutsch", "🇩🇪"),
    ENGLISH("en", "English", "English", "🇬🇧"),
    SPANISH("es", "Spanish", "Español", "🇪🇸"),
    FRENCH("fr", "French", "Français", "🇫🇷"),
    ITALIAN("it", "Italian", "Italiano", "🇮🇹"),
    PORTUGUESE("pt", "Portuguese", "Português", "🇵🇹"),
    DUTCH("nl", "Dutch", "Nederlands", "🇳🇱"),
    POLISH("pl", "Polish", "Polski", "🇵🇱"),
    RUSSIAN("ru", "Russian", "Русский", "🇷🇺"),
    JAPANESE("ja", "Japanese", "日本語", "🇯🇵"),
    KOREAN("ko", "Korean", "한국어", "🇰🇷"),
    CHINESE("zh", "Chinese", "中文", "🇨🇳"),
    TURKISH("tr", "Turkish", "Türkçe", "🇹🇷"),
    ARABIC("ar", "Arabic", "العربية", "🇸🇦"),
    HINDI("hi", "Hindi", "हिन्दी", "🇮🇳"),
    SWEDISH("sv", "Swedish", "Svenska", "🇸🇪"),
    NORWEGIAN("no", "Norwegian", "Norsk", "🇳🇴"),
    DANISH("da", "Danish", "Dansk", "🇩🇰"),
    FINNISH("fi", "Finnish", "Suomi", "🇫🇮"),
    GREEK("el", "Greek", "Ελληνικά", "🇬🇷"),
    CZECH("cs", "Czech", "Čeština", "🇨🇿"),
    ROMANIAN("ro", "Romanian", "Română", "🇷🇴"),
    HUNGARIAN("hu", "Hungarian", "Magyar", "🇭🇺"),
    UKRAINIAN("uk", "Ukrainian", "Українська", "🇺🇦"),
    VIETNAMESE("vi", "Vietnamese", "Tiếng Việt", "🇻🇳"),
    THAI("th", "Thai", "ไทย", "🇹🇭"),
    INDONESIAN("id", "Indonesian", "Bahasa Indonesia", "🇮🇩");

    companion object {
        fun fromCode(code: String): Language? = entries.find { it.code == code }
    }
}

/**
 * CEFR-based language proficiency levels.
 */
enum class LanguageLevel(
    val code: String,
    val displayName: String,
    val description: String,
    val minXp: Int
) {
    A1("a1", "Beginner", "Basic phrases and expressions", 0),
    A2("a2", "Elementary", "Everyday expressions and basic phrases", 1000),
    B1("b1", "Intermediate", "Main points on familiar matters", 3000),
    B2("b2", "Upper-Intermediate", "Complex texts and abstract topics", 6000),
    C1("c1", "Advanced", "Demanding texts and implicit meaning", 10000),
    C2("c2", "Proficient", "Near-native fluency", 15000);

    companion object {
        fun fromXp(xp: Int): LanguageLevel {
            return entries.sortedByDescending { it.minXp }
                .first { xp >= it.minXp }
        }

        fun fromCode(code: String): LanguageLevel? = entries.find { it.code == code }
    }

    fun progressToNextLevel(currentXp: Int): Float {
        val nextLevel = entries.getOrNull(ordinal + 1) ?: return 1f
        val xpInLevel = currentXp - minXp
        val xpForNextLevel = nextLevel.minXp - minXp
        return (xpInLevel.toFloat() / xpForNextLevel).coerceIn(0f, 1f)
    }
}
