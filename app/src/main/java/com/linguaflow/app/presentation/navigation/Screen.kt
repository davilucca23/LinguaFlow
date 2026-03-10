package com.linguaflow.app.presentation.navigation

/**
 * Type-safe navigation routes.
 */
sealed class Screen(val route: String) {
    
    // Onboarding flow
    data object Splash : Screen("splash")
    data object Welcome : Screen("welcome")
    data object LanguageSelection : Screen("language_selection")
    data object NativeLanguageSelection : Screen("native_language_selection")
    data object LevelAssessment : Screen("level_assessment")
    data object DailyGoalSelection : Screen("daily_goal_selection")
    data object OnboardingComplete : Screen("onboarding_complete")
    
    // Main app screens
    data object Home : Screen("home")
    data object Learn : Screen("learn")
    data object Review : Screen("review")
    data object Practice : Screen("practice")
    data object Profile : Screen("profile")
    data object Leaderboard : Screen("leaderboard")
    
    // Course & Lesson screens
    data class CourseDetail(val courseId: String) : Screen("course/$courseId")
    data class UnitDetail(val unitId: String) : Screen("unit/$unitId")
    data class LessonScreen(val lessonId: String) : Screen("lesson/$lessonId")
    data class LessonComplete(
        val lessonId: String,
        val score: Float,
        val xpEarned: Int,
        val perfectScore: Boolean
    ) : Screen("lesson_complete/$lessonId?score=$score&xp=$xpEarned&perfect=$perfectScore")
    
    // Vocabulary screens
    data object VocabularyList : Screen("vocabulary_list")
    data class VocabularyDetail(val vocabularyId: String) : Screen("vocabulary/$vocabularyId")
    data object VocabularyReview : Screen("vocabulary_review")
    
    // Settings screens
    data object Settings : Screen("settings")
    data object NotificationSettings : Screen("settings/notifications")
    data object AppearanceSettings : Screen("settings/appearance")
    data object LanguageSettings : Screen("settings/language")
    
    // Add Language (post-onboarding)
    data object AddLanguage : Screen("add_language")

    // Statistics & Achievements
    data object Statistics : Screen("statistics")
    data object Achievements : Screen("achievements")
    data class AchievementDetail(val achievementId: String) : Screen("achievement/$achievementId")
}

/**
 * Navigation destinations for bottom navigation.
 */
enum class BottomNavItem(
    val screen: Screen,
    val title: String,
    val icon: String
) {
    HOME(Screen.Home, "Home", "🏠"),
    LEARN(Screen.Learn, "Lernen", "📚"),
    REVIEW(Screen.Review, "Wiederholen", "🔄"),
    PROFILE(Screen.Profile, "Profil", "👤")
}
