package com.linguaflow.app.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.linguaflow.app.presentation.ui.screens.home.HomeScreen
import com.linguaflow.app.presentation.ui.screens.learn.LearnScreen
import com.linguaflow.app.presentation.ui.screens.lesson.LessonScreen
import com.linguaflow.app.presentation.ui.screens.onboarding.DailyGoalScreen
import com.linguaflow.app.presentation.ui.screens.onboarding.LanguageSelectionScreen
import com.linguaflow.app.presentation.ui.screens.onboarding.LevelAssessmentScreen
import com.linguaflow.app.presentation.ui.screens.onboarding.NativeLanguageScreen
import com.linguaflow.app.presentation.ui.screens.onboarding.OnboardingCompleteScreen
import com.linguaflow.app.presentation.ui.screens.onboarding.OnboardingViewModel
import com.linguaflow.app.presentation.ui.screens.onboarding.WelcomeScreen
import com.linguaflow.app.presentation.ui.screens.practice.PracticeScreen
import com.linguaflow.app.presentation.ui.screens.profile.AddLanguageScreen
import com.linguaflow.app.presentation.ui.screens.profile.ProfileScreen
import com.linguaflow.app.presentation.ui.screens.review.ReviewScreen
import com.linguaflow.app.presentation.ui.screens.settings.SettingsScreen

private const val ANIMATION_DURATION = 300
private const val ONBOARDING_GRAPH_ROUTE = "onboarding_graph"

/**
 * Main navigation host for LinguaFlow.
 */
@Composable
fun LinguaFlowNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(ANIMATION_DURATION)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(ANIMATION_DURATION)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(ANIMATION_DURATION)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(ANIMATION_DURATION)
            )
        }
    ) {
        // Onboarding Flow - Nested Navigation Graph with SHARED ViewModel
        navigation(
            startDestination = Screen.Welcome.route,
            route = ONBOARDING_GRAPH_ROUTE
        ) {
            composable(
                route = Screen.Welcome.route,
                enterTransition = { fadeIn(tween(ANIMATION_DURATION)) },
                exitTransition = { fadeOut(tween(ANIMATION_DURATION)) }
            ) {
                WelcomeScreen(
                    onGetStarted = { navController.navigate(Screen.NativeLanguageSelection.route) }
                )
            }

            composable(route = Screen.NativeLanguageSelection.route) { backStackEntry ->
                // Get ViewModel scoped to the onboarding graph - SHARED across all onboarding screens!
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(ONBOARDING_GRAPH_ROUTE)
                }
                val onboardingViewModel: OnboardingViewModel = hiltViewModel(parentEntry)
                
                NativeLanguageScreen(
                    onLanguageSelected = { language -> 
                        onboardingViewModel.setNativeLanguage(language)
                    },
                    onContinue = { navController.navigate(Screen.LanguageSelection.route) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(route = Screen.LanguageSelection.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(ONBOARDING_GRAPH_ROUTE)
                }
                val onboardingViewModel: OnboardingViewModel = hiltViewModel(parentEntry)
                
                LanguageSelectionScreen(
                    onLanguageSelected = { language -> 
                        onboardingViewModel.setTargetLanguage(language)
                    },
                    onContinue = { navController.navigate(Screen.LevelAssessment.route) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(route = Screen.LevelAssessment.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(ONBOARDING_GRAPH_ROUTE)
                }
                val onboardingViewModel: OnboardingViewModel = hiltViewModel(parentEntry)
                
                LevelAssessmentScreen(
                    onLevelSelected = { level ->
                        onboardingViewModel.setLanguageLevel(level)
                    },
                    onContinue = { navController.navigate(Screen.DailyGoalSelection.route) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(route = Screen.DailyGoalSelection.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(ONBOARDING_GRAPH_ROUTE)
                }
                val onboardingViewModel: OnboardingViewModel = hiltViewModel(parentEntry)
                
                DailyGoalScreen(
                    onGoalSelected = { minutes ->
                        onboardingViewModel.setDailyGoal(minutes)
                    },
                    onContinue = {
                        navController.navigate(Screen.OnboardingComplete.route)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.OnboardingComplete.route,
                enterTransition = { fadeIn(tween(ANIMATION_DURATION)) }
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(ONBOARDING_GRAPH_ROUTE)
                }
                val onboardingViewModel: OnboardingViewModel = hiltViewModel(parentEntry)
                val uiState by onboardingViewModel.uiState.collectAsState()
                
                OnboardingCompleteScreen(
                    selectedLanguage = uiState.targetLanguage?.displayName ?: "Englisch",
                    onStartLearning = {
                        onboardingViewModel.completeOnboarding {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(ONBOARDING_GRAPH_ROUTE) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }

        // Main App Screens
        composable(
            route = Screen.Home.route,
            enterTransition = { fadeIn(tween(ANIMATION_DURATION)) },
            exitTransition = { fadeOut(tween(ANIMATION_DURATION)) }
        ) {
            HomeScreen(
                onStartLesson = { lessonId ->
                    navController.navigate("lesson/$lessonId")
                },
                onNavigateToLearn = { navController.navigate(Screen.Learn.route) }
            )
        }

        composable(
            route = Screen.Learn.route,
            enterTransition = { fadeIn(tween(ANIMATION_DURATION)) },
            exitTransition = { fadeOut(tween(ANIMATION_DURATION)) }
        ) {
            LearnScreen(
                onLessonClick = { lessonId ->
                    navController.navigate("lesson/$lessonId")
                }
            )
        }

        composable(
            route = Screen.Practice.route,
            enterTransition = { fadeIn(tween(ANIMATION_DURATION)) },
            exitTransition = { fadeOut(tween(ANIMATION_DURATION)) }
        ) {
            PracticeScreen(
                onClose = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Review.route,
            enterTransition = { fadeIn(tween(ANIMATION_DURATION)) },
            exitTransition = { fadeOut(tween(ANIMATION_DURATION)) }
        ) {
            ReviewScreen(
                onStartReview = { reviewId ->
                    // TODO: Navigate to review session
                }
            )
        }

        composable(
            route = Screen.Profile.route,
            enterTransition = { fadeIn(tween(ANIMATION_DURATION)) },
            exitTransition = { fadeOut(tween(ANIMATION_DURATION)) }
        ) {
            ProfileScreen(
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onAddLanguage = { navController.navigate(Screen.AddLanguage.route) }
            )
        }

        // Add Language Screen (post-onboarding)
        composable(
            route = Screen.AddLanguage.route,
            enterTransition = { fadeIn(tween(ANIMATION_DURATION)) },
            exitTransition = { fadeOut(tween(ANIMATION_DURATION)) }
        ) {
            AddLanguageScreen(
                onLanguageAdded = { 
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Profile.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Settings.route,
            enterTransition = { fadeIn(tween(ANIMATION_DURATION)) },
            exitTransition = { fadeOut(tween(ANIMATION_DURATION)) }
        ) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Lesson Screen with argument
        composable(
            route = "lesson/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            LessonScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
