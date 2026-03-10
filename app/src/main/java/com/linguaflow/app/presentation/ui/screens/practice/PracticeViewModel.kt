package com.linguaflow.app.presentation.ui.screens.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.ReviewQuality
import com.linguaflow.app.domain.model.Vocabulary
import com.linguaflow.app.domain.repository.VocabularyRepository
import com.linguaflow.app.domain.usecase.vocabulary.ReviewVocabularyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for vocabulary practice screen.
 */
@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val vocabularyRepository: VocabularyRepository,
    private val reviewVocabularyUseCase: ReviewVocabularyUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    // Default language for practice - could be configurable
    private val currentLanguage = Language.ENGLISH

    init {
        loadVocabularyToReview()
    }

    private fun loadVocabularyToReview() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            vocabularyRepository.getVocabularyDueForReview(currentLanguage)
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Error loading vocabulary"
                        )
                    }
                }
                .collect { vocabularyList ->
                    _uiState.update {
                        it.copy(
                            vocabularyList = vocabularyList,
                            currentIndex = 0,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun showAnswer() {
        _uiState.update { it.copy(isAnswerRevealed = true) }
    }

    fun rateAnswer(quality: Int) {
        val currentVocab = _uiState.value.currentVocabulary ?: return
        val reviewQuality = ReviewQuality.fromValue(quality)

        viewModelScope.launch {
            // Use SM-2 algorithm to update spaced repetition data
            reviewVocabularyUseCase(currentVocab.id, reviewQuality)

            // Track stats
            _uiState.update {
                it.copy(
                    reviewed = it.reviewed + 1,
                    correct = if (quality >= 3) it.correct + 1 else it.correct
                )
            }

            // Move to next
            proceedToNext()
        }
    }

    private fun proceedToNext() {
        val currentIndex = _uiState.value.currentIndex
        val totalItems = _uiState.value.vocabularyList.size

        if (currentIndex < totalItems - 1) {
            _uiState.update {
                it.copy(
                    currentIndex = currentIndex + 1,
                    isAnswerRevealed = false
                )
            }
        } else {
            // Practice session complete
            _uiState.update {
                it.copy(isPracticeComplete = true)
            }
        }
    }

    fun restartPractice() {
        _uiState.update {
            PracticeUiState()
        }
        loadVocabularyToReview()
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

/**
 * UI state for practice screen.
 */
data class PracticeUiState(
    val vocabularyList: List<Vocabulary> = emptyList(),
    val currentIndex: Int = 0,
    val isAnswerRevealed: Boolean = false,
    val reviewed: Int = 0,
    val correct: Int = 0,
    val isLoading: Boolean = false,
    val isPracticeComplete: Boolean = false,
    val error: String? = null
) {
    val currentVocabulary: Vocabulary?
        get() = vocabularyList.getOrNull(currentIndex)

    val progress: Float
        get() = if (vocabularyList.isNotEmpty()) {
            (currentIndex + 1).toFloat() / vocabularyList.size
        } else 0f

    val progressText: String
        get() = "${currentIndex + 1}/${vocabularyList.size}"

    val accuracy: Float
        get() = if (reviewed > 0) correct.toFloat() / reviewed else 0f

    val hasVocabulary: Boolean
        get() = vocabularyList.isNotEmpty()
}
