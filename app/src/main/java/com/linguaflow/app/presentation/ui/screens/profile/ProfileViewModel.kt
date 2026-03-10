package com.linguaflow.app.presentation.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.linguaflow.app.domain.model.Achievement
import com.linguaflow.app.domain.model.DarkModePreference
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.StreakData
import com.linguaflow.app.domain.model.User
import com.linguaflow.app.domain.repository.ProgressRepository
import com.linguaflow.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Profile screen.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            userRepository.getCurrentUser()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message
                        )
                    }
                }
                .collect { user ->
                    _uiState.update {
                        it.copy(
                            user = user,
                            isLoading = false
                        )
                    }
                }
        }

        viewModelScope.launch {
            progressRepository.getStreakData()
                .catch { /* Ignore */ }
                .collect { streak ->
                    _uiState.update { it.copy(streakData = streak) }
                }
        }

        viewModelScope.launch {
            progressRepository.getAchievements()
                .catch { /* Ignore */ }
                .collect { achievements ->
                    _uiState.update { it.copy(achievements = achievements) }
                }
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val currentPref = _uiState.value.user?.settings?.darkModePreference == DarkModePreference.DARK
            userRepository.updateDarkModePreference(!currentPref)
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            userRepository.updateNotificationPreference(enabled)
        }
    }

    fun updateDailyGoal(minutes: Int) {
        viewModelScope.launch {
            userRepository.updateDailyGoal(minutes)
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
            _uiState.update { it.copy(isLoggedOut = true) }
        }
    }

    /**
     * Adds a new learning language and sets it as the active course.
     */
    fun addLanguage(language: Language, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val result = userRepository.addLearningLanguage(language)
            
            if (result is com.linguaflow.app.util.Result.Success) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        languageAdded = true
                    ) 
                }
                // Reload profile data to reflect changes
                loadProfileData()
                onSuccess()
            } else {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Sprache konnte nicht hinzugefügt werden"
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
 * UI state for the Profile screen.
 */
data class ProfileUiState(
    val user: User? = null,
    val streakData: StreakData? = null,
    val achievements: List<Achievement> = emptyList(),
    val isLoading: Boolean = false,
    val isLoggedOut: Boolean = false,
    val languageAdded: Boolean = false,
    val error: String? = null
) {
    val displayName: String
        get() = user?.displayName ?: "Lerner"

    val totalXp: Int
        get() = user?.totalXp ?: 0

    val lessonsCompleted: Int
        get() = user?.lessonsCompleted ?: 0

    val currentStreak: Int
        get() = streakData?.currentStreak ?: 0

    val longestStreak: Int
        get() = streakData?.longestStreak ?: 0

    val learningLanguages: List<Language>
        get() = user?.learningLanguages?.map { it.language } ?: emptyList()

    val unlockedAchievements: List<Achievement>
        get() = achievements.filter { it.unlockedAt != null }

    val dailyGoalMinutes: Int
        get() = user?.settings?.dailyGoalMinutes ?: 10

    val notificationsEnabled: Boolean
        get() = user?.settings?.notificationsEnabled ?: true

    val darkModeEnabled: Boolean
        get() = user?.settings?.darkModePreference == DarkModePreference.DARK
}
