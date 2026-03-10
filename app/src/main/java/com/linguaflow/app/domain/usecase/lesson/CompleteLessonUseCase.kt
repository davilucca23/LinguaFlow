package com.linguaflow.app.domain.usecase.lesson

import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.LessonCompletionState
import com.linguaflow.app.domain.repository.LessonRepository
import com.linguaflow.app.domain.repository.ProgressRepository
import com.linguaflow.app.domain.repository.XpSource
import com.linguaflow.app.util.Result
import javax.inject.Inject

/**
 * Use case to complete a lesson and handle all side effects.
 */
class CompleteLessonUseCase @Inject constructor(
    private val lessonRepository: LessonRepository,
    private val progressRepository: ProgressRepository
) {
    suspend operator fun invoke(
        lessonId: String,
        language: Language,
        score: Float,
        xpEarned: Int,
        perfectScore: Boolean,
        timeSpentMinutes: Int
    ): Result<LessonCompletionResult> {
        // Complete the lesson
        val completionResult = lessonRepository.completeLesson(
            lessonId = lessonId,
            score = score,
            xpEarned = xpEarned,
            perfectScore = perfectScore
        )

        if (completionResult is Result.Error) {
            return Result.Error(completionResult.exception)
        }

        val completion = (completionResult as Result.Success).data

        // Add XP and record activity
        val xpResult = progressRepository.addXp(
            language = language,
            xp = xpEarned,
            source = XpSource.LESSON
        )

        progressRepository.recordActivity(
            language = language,
            minutesSpent = timeSpentMinutes,
            lessonsCompleted = 1
        )

        // Check for new achievements
        val achievements = progressRepository.checkAchievements()

        return Result.Success(
            LessonCompletionResult(
                completion = completion,
                xpResult = if (xpResult is Result.Success) xpResult.data else null,
                newAchievements = if (achievements is Result.Success) achievements.data else emptyList()
            )
        )
    }
}

data class LessonCompletionResult(
    val completion: LessonCompletionState.Completed,
    val xpResult: com.linguaflow.app.domain.repository.XpResult?,
    val newAchievements: List<com.linguaflow.app.domain.model.Achievement>
)
