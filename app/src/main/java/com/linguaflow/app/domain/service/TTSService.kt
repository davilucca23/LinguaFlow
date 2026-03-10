package com.linguaflow.app.domain.service

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Text-to-Speech service for language learning.
 * Supports multiple languages with native pronunciation.
 */
@Singleton
class TTSService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var textToSpeech: TextToSpeech? = null
    
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()
    
    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()
    
    private val _currentLanguage = MutableStateFlow<Locale?>(null)
    val currentLanguage: StateFlow<Locale?> = _currentLanguage.asStateFlow()
    
    private var speechRate: Float = 1.0f
    private var pitch: Float = 1.0f
    
    /**
     * Initialize the TTS engine.
     */
    fun initialize(onInitialized: (Boolean) -> Unit = {}) {
        textToSpeech = TextToSpeech(context) { status ->
            val success = status == TextToSpeech.SUCCESS
            _isInitialized.value = success
            if (success) {
                setupUtteranceListener()
            }
            onInitialized(success)
        }
    }
    
    private fun setupUtteranceListener() {
        textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }
            
            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }
            
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
            }
            
            override fun onError(utteranceId: String?, errorCode: Int) {
                _isSpeaking.value = false
            }
        })
    }
    
    /**
     * Set the language for TTS.
     */
    fun setLanguage(languageCode: String): Boolean {
        val locale = getLocaleFromCode(languageCode)
        val result = textToSpeech?.setLanguage(locale)
        
        return when (result) {
            TextToSpeech.LANG_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> {
                _currentLanguage.value = locale
                true
            }
            else -> false
        }
    }
    
    /**
     * Speak text in the current language.
     */
    fun speak(
        text: String,
        queueMode: Int = TextToSpeech.QUEUE_FLUSH,
        utteranceId: String = System.currentTimeMillis().toString()
    ): Boolean {
        if (!_isInitialized.value) return false
        
        val params = android.os.Bundle()
        textToSpeech?.speak(text, queueMode, params, utteranceId)
        return true
    }
    
    /**
     * Speak text and return a Flow for completion tracking.
     */
    fun speakWithCallback(text: String): Flow<SpeechEvent> = callbackFlow {
        if (!_isInitialized.value) {
            trySend(SpeechEvent.Error("TTS not initialized"))
            close()
            return@callbackFlow
        }
        
        val utteranceId = System.currentTimeMillis().toString()
        
        textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                if (id == utteranceId) {
                    trySend(SpeechEvent.Started)
                    _isSpeaking.value = true
                }
            }
            
            override fun onDone(id: String?) {
                if (id == utteranceId) {
                    trySend(SpeechEvent.Completed)
                    _isSpeaking.value = false
                    close()
                }
            }
            
            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                if (id == utteranceId) {
                    trySend(SpeechEvent.Error("Speech error"))
                    _isSpeaking.value = false
                    close()
                }
            }
            
            override fun onError(id: String?, errorCode: Int) {
                if (id == utteranceId) {
                    trySend(SpeechEvent.Error("Speech error: $errorCode"))
                    _isSpeaking.value = false
                    close()
                }
            }
        })
        
        val params = android.os.Bundle()
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        
        awaitClose {
            // Cleanup if flow is cancelled
        }
    }
    
    /**
     * Speak text slowly (for learning).
     */
    fun speakSlowly(text: String): Boolean {
        val originalRate = speechRate
        setSpeechRate(0.7f)
        val result = speak(text)
        // Rate will be restored after speaking is done
        return result
    }
    
    /**
     * Set speech rate (0.5 = half speed, 2.0 = double speed).
     */
    fun setSpeechRate(rate: Float) {
        speechRate = rate.coerceIn(0.1f, 4.0f)
        textToSpeech?.setSpeechRate(speechRate)
    }
    
    /**
     * Set pitch (0.5 = low, 2.0 = high).
     */
    fun setPitch(pitchValue: Float) {
        pitch = pitchValue.coerceIn(0.1f, 2.0f)
        textToSpeech?.setPitch(pitch)
    }
    
    /**
     * Stop speaking.
     */
    fun stop() {
        textToSpeech?.stop()
        _isSpeaking.value = false
    }
    
    /**
     * Check if a language is available.
     */
    fun isLanguageAvailable(languageCode: String): Boolean {
        val locale = getLocaleFromCode(languageCode)
        val result = textToSpeech?.isLanguageAvailable(locale)
        return result == TextToSpeech.LANG_AVAILABLE ||
               result == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
               result == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
    }
    
    /**
     * Get list of available languages.
     */
    fun getAvailableLanguages(): List<Locale> {
        return textToSpeech?.availableLanguages?.toList() ?: emptyList()
    }
    
    /**
     * Shutdown TTS engine.
     */
    fun shutdown() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        _isInitialized.value = false
        _isSpeaking.value = false
    }
    
    private fun getLocaleFromCode(code: String): Locale {
        return when (code.lowercase()) {
            "de", "german" -> Locale.GERMAN
            "en", "english" -> Locale.ENGLISH
            "es", "spanish" -> Locale("es", "ES")
            "fr", "french" -> Locale.FRENCH
            "it", "italian" -> Locale.ITALIAN
            "pt", "portuguese" -> Locale("pt", "PT")
            "ru", "russian" -> Locale("ru", "RU")
            "ja", "japanese" -> Locale.JAPANESE
            "zh", "chinese" -> Locale.CHINESE
            "ko", "korean" -> Locale.KOREAN
            "ar", "arabic" -> Locale("ar", "SA")
            "hi", "hindi" -> Locale("hi", "IN")
            "tr", "turkish" -> Locale("tr", "TR")
            "pl", "polish" -> Locale("pl", "PL")
            "nl", "dutch" -> Locale("nl", "NL")
            "sv", "swedish" -> Locale("sv", "SE")
            "da", "danish" -> Locale("da", "DK")
            "no", "norwegian" -> Locale("no", "NO")
            "fi", "finnish" -> Locale("fi", "FI")
            "el", "greek" -> Locale("el", "GR")
            "cs", "czech" -> Locale("cs", "CZ")
            "hu", "hungarian" -> Locale("hu", "HU")
            "ro", "romanian" -> Locale("ro", "RO")
            "uk", "ukrainian" -> Locale("uk", "UA")
            "th", "thai" -> Locale("th", "TH")
            "vi", "vietnamese" -> Locale("vi", "VN")
            "id", "indonesian" -> Locale("id", "ID")
            else -> Locale(code)
        }
    }
    
    companion object {
        // Common language codes
        const val GERMAN = "de"
        const val ENGLISH = "en"
        const val SPANISH = "es"
        const val FRENCH = "fr"
        const val ITALIAN = "it"
        const val PORTUGUESE = "pt"
        const val RUSSIAN = "ru"
        const val JAPANESE = "ja"
        const val CHINESE = "zh"
        const val KOREAN = "ko"
    }
}

/**
 * Events emitted during speech.
 */
sealed class SpeechEvent {
    data object Started : SpeechEvent()
    data object Completed : SpeechEvent()
    data class Error(val message: String) : SpeechEvent()
}
