package com.linguaflow.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.linguaflow.app.domain.model.DarkModePreference
import com.linguaflow.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main ViewModel for app-level state.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        observeAppState()
    }

    private fun observeAppState() {
        viewModelScope.launch {
            combine(
                userRepository.hasCompletedOnboarding(),
                userRepository.getDarkModePreference()
            ) { hasCompletedOnboarding, darkModePreference ->
                MainUiState(
                    isLoading = false,
                    hasCompletedOnboarding = hasCompletedOnboarding,
                    darkModePreference = darkModePreference
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}

/**
 * UI state for the main app.
 */
data class MainUiState(
    val isLoading: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val darkModePreference: DarkModePreference = DarkModePreference.SYSTEM
)
