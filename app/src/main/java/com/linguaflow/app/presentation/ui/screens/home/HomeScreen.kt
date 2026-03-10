package com.linguaflow.app.presentation.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import com.linguaflow.app.presentation.ui.theme.AuroraGradients
import com.linguaflow.app.presentation.ui.components.glass.GlassButton
import com.linguaflow.app.presentation.ui.components.glass.GlassProgressRing
import com.linguaflow.app.presentation.ui.components.glass.StreakBadge
import com.linguaflow.app.presentation.ui.components.glass.XpBadge
import com.linguaflow.app.presentation.ui.theme.glassCard
import com.linguaflow.app.presentation.ui.theme.glassChip
import com.linguaflow.app.presentation.ui.theme.accentGlass
import com.linguaflow.app.presentation.ui.theme.primaryGlass
import kotlinx.coroutines.delay

/**
 * Home/Dashboard screen with Aurora Glass design.
 * Features glassmorphism effects, ambient glows, and modern animations.
 */
@Composable
fun HomeScreen(
    onStartLesson: (String) -> Unit,
    onNavigateToLearn: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        showContent = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = AuroraGradients.AuroraBackground)
    ) {
        // Ambient glow effects
        AmbientGlowEffects()

        // Main content
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header with greeting and stats
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -30 }
                ) {
                    HomeHeader(
                        displayName = uiState.displayName,
                        streakDays = uiState.currentStreak,
                        totalXp = uiState.user?.totalXp ?: 0
                    )
                }
            }

            // Daily Progress Card with glass effect
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(tween(400, 100)) + slideInVertically(tween(400, 100)) { 30 }
                ) {
                    GlassDailyProgressCard(
                        progress = uiState.dailyGoalProgress,
                        minutesLearned = uiState.minutesLearned,
                        goalMinutes = uiState.dailyGoalMinutes,
                        xpEarned = uiState.todayXp,
                        hasCompletedGoal = uiState.hasCompletedTodaysGoal
                    )
                }
            }

            // Continue Learning Card with gradient
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(tween(400, 200)) + slideInVertically(tween(400, 200)) { 30 }
                ) {
                    GlassContinueLearningCard(
                        languageFlag = uiState.activeCourse?.language?.flagEmoji 
                            ?: uiState.targetLanguage?.flagEmoji 
                            ?: "🌍",
                        languageName = uiState.activeCourse?.language?.nativeName 
                            ?: uiState.targetLanguage?.nativeName 
                            ?: "Sprache wählen",
                        courseName = uiState.activeCourse?.title ?: "Grundkurs",
                        lessonName = uiState.nextLesson?.title ?: "Nächste Lektion",
                        hasMultipleCourses = uiState.enrolledCourses.size > 1,
                        onFlagClick = { viewModel.toggleCourseSwitcher() },
                        onClick = {
                            uiState.nextLesson?.let { lesson ->
                                onStartLesson(lesson.id)
                            } ?: onNavigateToLearn()
                        }
                    )
                }
            }
            
            // Course Switcher (Duolingo-style)
            if (uiState.showCourseSwitcher && uiState.enrolledCourses.isNotEmpty()) {
                item {
                    CourseSwitcherSection(
                        courses = uiState.enrolledCourses,
                        activeCourseId = uiState.activeCourse?.id,
                        onCourseSelect = { courseId -> viewModel.switchCourse(courseId) }
                    )
                }
            }

            // Stats Row with glass cards
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(tween(400, 300)) + slideInVertically(tween(400, 300)) { 30 }
                ) {
                    GlassStatsRow(
                        streakDays = uiState.currentStreak,
                        totalXp = uiState.user?.totalXp ?: 0,
                        lessonsCompleted = uiState.user?.lessonsCompleted ?: 0
                    )
                }
            }

            // Quick Actions
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(tween(400, 400)) + slideInVertically(tween(400, 400)) { 30 }
                ) {
                    GlassQuickActionsSection(
                        onPracticeVocab = { },
                        onReviewMistakes = { },
                        onDailyChallenge = { }
                    )
                }
            }

            // Motivational section
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(tween(400, 500))
                ) {
                    GlassMotivationalCard()
                }
            }
            
            // Bottom spacing for navigation
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun AmbientGlowEffects() {
    // Cyan glow top-left
    Box(
        modifier = Modifier
            .size(300.dp)
            .blur(150.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuroraColors.NeonCyan.copy(alpha = 0.15f),
                        Color.Transparent
                    )
                )
            )
    )
    
    // Purple glow bottom-right
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .blur(150.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraColors.ElectricPurple.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
private fun HomeHeader(
    displayName: String,
    streakDays: Int,
    totalXp: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hallo, $displayName! 👋",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = AuroraColors.PureWhite
            )
            Text(
                text = "Bereit für heute?",
                style = MaterialTheme.typography.bodyMedium,
                color = AuroraColors.SoftWhite
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Streak badge
            StreakBadge(streakDays = streakDays)
            
            // Notification button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .glassCard()
                    .clip(CircleShape)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Benachrichtigungen",
                    tint = AuroraColors.SoftWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun GlassDailyProgressCard(
    progress: Float,
    minutesLearned: Int,
    goalMinutes: Int,
    xpEarned: Int,
    hasCompletedGoal: Boolean
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000),
        label = "progress"
    )

    val cardModifier = if (hasCompletedGoal) {
        Modifier
            .fillMaxWidth()
            .accentGlass(accentColor = AuroraColors.AuroraGreen)
    } else {
        Modifier
            .fillMaxWidth()
            .glassCard()
    }

    Box(
        modifier = cardModifier
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (hasCompletedGoal) "Ziel erreicht! 🎉" else "Tagesziel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AuroraColors.PureWhite
                )
                XpBadge(xp = xpEarned)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Custom glass progress ring
                GlassProgressRing(
                    progress = animatedProgress,
                    modifier = Modifier.size(90.dp)
                )

                Spacer(modifier = Modifier.width(24.dp))

                Column {
                    Text(
                        text = "$minutesLearned von $goalMinutes Minuten",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = AuroraColors.PureWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (hasCompletedGoal) {
                            "Weiter so! Du bist auf einem guten Weg."
                        } else {
                            "Noch ${goalMinutes - minutesLearned} Minuten bis zum Tagesziel"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraColors.SoftWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassContinueLearningCard(
    languageFlag: String,
    languageName: String,
    courseName: String,
    lessonName: String,
    hasMultipleCourses: Boolean = false,
    onFlagClick: () -> Unit = {},
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .primaryGlass()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Clickable flag for course switching
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onFlagClick)
                        .padding(4.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = languageFlag,
                            fontSize = 44.sp
                        )
                        if (hasMultipleCourses) {
                            Text(
                                text = "▼",
                                fontSize = 10.sp,
                                color = AuroraColors.SoftWhite
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Weiter lernen",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AuroraColors.PureWhite
                    )
                    Text(
                        text = "$courseName • $lessonName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AuroraColors.SoftWhite
                    )
                }
            }

            GlassButton(
                onClick = onClick,
                text = "▶ Start",
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}

@Composable
private fun CourseSwitcherSection(
    courses: List<com.linguaflow.app.domain.model.Course>,
    activeCourseId: String?,
    onCourseSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard()
            .padding(16.dp)
    ) {
        Text(
            text = "Kurse wechseln",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = AuroraColors.PureWhite,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(courses) { course ->
                val isActive = course.id == activeCourseId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isActive) AuroraColors.GlassHighlight.copy(alpha = 0.3f)
                            else Color.Transparent
                        )
                        .clickable { onCourseSelect(course.id) }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = course.language.flagEmoji,
                            fontSize = 36.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = course.language.nativeName,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isActive) AuroraColors.NeonCyan else AuroraColors.SoftWhite,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isActive) {
                            Text(
                                text = "Aktiv",
                                style = MaterialTheme.typography.labelSmall,
                                color = AuroraColors.NeonCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassStatsRow(
    streakDays: Int,
    totalXp: Int,
    lessonsCompleted: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassStatCard(
            modifier = Modifier.weight(1f),
            emoji = "🔥",
            value = "$streakDays",
            label = "Tage Streak",
            accentColor = AuroraColors.SunriseOrange
        )
        GlassStatCard(
            modifier = Modifier.weight(1f),
            emoji = "⭐",
            value = "$totalXp",
            label = "Gesamt XP",
            accentColor = AuroraColors.NeonCyan
        )
        GlassStatCard(
            modifier = Modifier.weight(1f),
            emoji = "📚",
            value = "$lessonsCompleted",
            label = "Lektionen",
            accentColor = AuroraColors.ElectricPurple
        )
    }
}

@Composable
private fun GlassStatCard(
    emoji: String,
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.glassCard()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 26.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = AuroraColors.SoftWhite,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun GlassQuickActionsSection(
    onPracticeVocab: () -> Unit,
    onReviewMistakes: () -> Unit,
    onDailyChallenge: () -> Unit
) {
    Column {
        Text(
            text = "Schnellaktionen",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = AuroraColors.PureWhite
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassQuickActionChip(
                    emoji = "📝",
                    text = "Vokabeln üben",
                    onClick = onPracticeVocab
                )
            }
            item {
                GlassQuickActionChip(
                    emoji = "🔄",
                    text = "Fehler wiederholen",
                    onClick = onReviewMistakes
                )
            }
            item {
                GlassQuickActionChip(
                    emoji = "🏆",
                    text = "Tägliche Challenge",
                    onClick = onDailyChallenge
                )
            }
        }
    }
}

@Composable
private fun GlassQuickActionChip(
    emoji: String,
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .glassChip()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = AuroraColors.SoftWhite
            )
        }
    }
}

@Composable
private fun GlassMotivationalCard() {
    val quotes = listOf(
        "Die Grenzen meiner Sprache bedeuten die Grenzen meiner Welt." to "Ludwig Wittgenstein",
        "Eine andere Sprache zu lernen ist ein zweites Leben zu gewinnen." to "Charlemagne",
        "Wer fremde Sprachen nicht kennt, weiß nichts von seiner eigenen." to "Johann Wolfgang von Goethe"
    )
    
    val randomQuote = remember { quotes.random() }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard()
    ) {
        // Subtle accent gradient overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            AuroraColors.ElectricPurple.copy(alpha = 0.05f),
                            AuroraColors.NeonCyan.copy(alpha = 0.05f)
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
        )
        
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "💡",
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "\"${randomQuote.first}\"",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = AuroraColors.PureWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "— ${randomQuote.second}",
                style = MaterialTheme.typography.bodySmall,
                color = AuroraColors.SoftWhite
            )
        }
    }
}
