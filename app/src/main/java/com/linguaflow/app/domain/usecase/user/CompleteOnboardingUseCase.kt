package com.linguaflow.app.domain.usecase.user

import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.LanguageLevel
import com.linguaflow.app.domain.model.User
import com.linguaflow.app.domain.repository.UserRepository
import com.linguaflow.app.util.Result
import javax.inject.Inject

/**
 * Use case to complete the onboarding process and create a new user.
 */
class CompleteOnboardingUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        nativeLanguage: Language,
        targetLanguage: Language,
        level: LanguageLevel,
        dailyGoalMinutes: Int
    ): Result<User> {
        if (nativeLanguage == targetLanguage) {
            return Result.Error(IllegalArgumentException("Native and learning language must be different"))
        }

        // Create user with default display name
        val createResult = userRepository.createUser(
            displayName = "Learner",
            nativeLanguage = nativeLanguage,
            learningLanguage = targetLanguage,
            level = level,
            dailyGoalMinutes = dailyGoalMinutes
        )

        // If user created successfully, mark onboarding as complete
        if (createResult is Result.Success) {
            userRepository.completeOnboarding()
        }

        return createResult
    }
}
