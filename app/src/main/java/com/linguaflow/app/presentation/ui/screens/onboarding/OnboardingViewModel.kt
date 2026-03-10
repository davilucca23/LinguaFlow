package com.linguaflow.app.presentation.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.LanguageLevel
import com.linguaflow.app.domain.usecase.user.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for managing onboarding state and flow.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboardingUseCase: CompleteOnboardingUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun setNativeLanguage(language: Language) {
        _uiState.update { it.copy(nativeLanguage = language) }
    }

    fun setTargetLanguage(language: Language) {
        _uiState.update { it.copy(targetLanguage = language) }
    }

    fun setLanguageLevel(level: LanguageLevel) {
        _uiState.update { it.copy(languageLevel = level) }
    }

    fun setDailyGoal(goal: DailyGoal) {
        _uiState.update { it.copy(dailyGoal = goal) }
    }

    fun completeOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                val state = _uiState.value
                completeOnboardingUseCase(
                    nativeLanguage = state.nativeLanguage ?: Language.GERMAN,
                    targetLanguage = state.targetLanguage ?: Language.ENGLISH,
                    level = state.languageLevel ?: LanguageLevel.A1,
                    dailyGoalMinutes = state.dailyGoal?.minutes ?: 10
                )
                
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        isOnboardingComplete = true
                    ) 
                }
                onComplete()
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Ein Fehler ist aufgetreten"
                    ) 
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

/**
 * UI state for the onboarding flow.
 */
data class OnboardingUiState(
    val nativeLanguage: Language? = null,
    val targetLanguage: Language? = null,
    val languageLevel: LanguageLevel? = null,
    val dailyGoal: DailyGoal? = null,
    val isLoading: Boolean = false,
    val isOnboardingComplete: Boolean = false,
    val error: String? = null
) {
    val selectedLanguageName: String
        get() = targetLanguage?.nativeName ?: "Englisch"
}
