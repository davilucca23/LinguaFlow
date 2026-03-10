package com.linguaflow.app.presentation.ui.screens.learn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.linguaflow.app.domain.model.Lesson
import com.linguaflow.app.domain.model.LearningUnit
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import com.linguaflow.app.presentation.ui.theme.AuroraGradients
import com.linguaflow.app.presentation.ui.theme.glassCard
import kotlinx.coroutines.delay

/**
 * Learn screen with Aurora Glass design and Duolingo-style skill tree.
 */
@Composable
fun LearnScreen(
    onLessonClick: (String) -> Unit,
    viewModel: LearnViewModel = hiltViewModel(),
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
        LearnAmbientGlows()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { -30 }
                ) {
                    LearnHeader(
                        courseTitle = uiState.course?.title ?: "Lernpfad",
                        lessonCount = uiState.course?.units?.sumOf { it.lessons.size } ?: 0
                    )
                }
            }

            // Loading state
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = AuroraColors.NeonCyan,
                            strokeWidth = 3.dp
                        )
                    }
                }
            } else {
                itemsIndexed(uiState.units) { unitIndex, unit ->
                    AnimatedVisibility(
                        visible = showContent,
                        enter = fadeIn(tween(300, unitIndex * 100)) + 
                                slideInVertically(tween(300, unitIndex * 100)) { 50 }
                    ) {
                        GlassUnitSection(
                            unit = unit,
                            unitIndex = unitIndex,
                            onLessonClick = onLessonClick,
                            isLessonCompleted = { uiState.isLessonCompleted(it) },
                            getLessonProgress = { uiState.getLessonProgress(it) },
                            isLessonLocked = { lesson -> uiState.isLessonLocked(lesson, unit.lessons) }
                        )
                    }
                }
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun LearnAmbientGlows() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Purple glow center-left
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.CenterStart)
                .offset(x = (-50).dp)
                .blur(120.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraColors.ElectricPurple.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )
        
        // Cyan glow bottom
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomCenter)
                .blur(150.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraColors.NeonCyan.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
private fun LearnHeader(
    courseTitle: String,
    lessonCount: Int
) {
    Column(
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text(
            text = courseTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = AuroraColors.PureWhite
        )
        Text(
            text = "$lessonCount Lektionen",
            style = MaterialTheme.typography.bodyMedium,
            color = AuroraColors.SoftWhite
        )
    }
}

@Composable
private fun GlassUnitSection(
    unit: LearningUnit,
    unitIndex: Int,
    onLessonClick: (String) -> Unit,
    isLessonCompleted: (String) -> Boolean,
    getLessonProgress: (String) -> Float,
    isLessonLocked: (Lesson) -> Boolean
) {
    // Aurora accent colors for units
    val colors = listOf(
        AuroraColors.NeonCyan,
        AuroraColors.ElectricPurple,
        AuroraColors.AuroraGreen,
        AuroraColors.CoralPink
    )
    val unitColor = colors[unitIndex % colors.size]

    Column {
        // Glass unit header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassCard()
        ) {
            // Accent gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                unitColor.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Unit number with gradient background
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    unitColor,
                                    unitColor.copy(alpha = 0.7f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${unitIndex + 1}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = AuroraColors.DeepSpaceBlue
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AuroraColors.PureWhite
                    )
                    Text(
                        text = unit.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraColors.SoftWhite
                    )
                }

                // Unit progress
                val completedLessons = unit.lessons.count { isLessonCompleted(it.id) }
                val totalLessons = unit.lessons.size
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$completedLessons/$totalLessons",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = unitColor
                    )
                    Text(
                        text = "abgeschlossen",
                        style = MaterialTheme.typography.labelSmall,
                        color = AuroraColors.SoftWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lessons in zig-zag pattern
        GlassLessonPath(
            lessons = unit.lessons,
            unitColor = unitColor,
            onLessonClick = onLessonClick,
            isLessonCompleted = isLessonCompleted,
            getLessonProgress = getLessonProgress,
            isLessonLocked = isLessonLocked
        )
    }
}

@Composable
private fun GlassLessonPath(
    lessons: List<Lesson>,
    unitColor: Color,
    onLessonClick: (String) -> Unit,
    isLessonCompleted: (String) -> Boolean,
    getLessonProgress: (String) -> Float,
    isLessonLocked: (Lesson) -> Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        lessons.forEachIndexed { index, lesson ->
            val isCompleted = isLessonCompleted(lesson.id)
            val isLocked = isLessonLocked(lesson)
            val progress = getLessonProgress(lesson.id)
            
            // Zig-zag offset
            val offset = when (index % 4) {
                0 -> 0.dp
                1 -> 40.dp
                2 -> 0.dp
                3 -> (-40).dp
                else -> 0.dp
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(x = offset),
                horizontalArrangement = Arrangement.Center
            ) {
                GlassLessonNode(
                    lesson = lesson,
                    isCompleted = isCompleted,
                    isLocked = isLocked,
                    progress = progress,
                    color = unitColor,
                    onClick = { if (!isLocked) onLessonClick(lesson.id) }
                )
            }

            // Connector line (except for last item)
            if (index < lessons.size - 1) {
                val nextOffset = when ((index + 1) % 4) {
                    0 -> 0.dp
                    1 -> 40.dp
                    2 -> 0.dp
                    3 -> (-40).dp
                    else -> 0.dp
                }
                
                Box(
                    modifier = Modifier
                        .height(32.dp)
                        .width(2.dp)
                        .offset(x = (offset + nextOffset) / 2)
                        .background(
                            if (isLessonCompleted(lessons[index].id)) {
                                unitColor
                            } else {
                                AuroraColors.GlassBorder
                            }
                        )
                )
            }
        }
    }
}

@Composable
private fun GlassLessonNode(
    lesson: Lesson,
    isCompleted: Boolean,
    isLocked: Boolean,
    progress: Float,
    color: Color,
    onClick: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(500),
        label = "progress"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(enabled = !isLocked, onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            // Progress ring
            if (!isCompleted && !isLocked && progress > 0) {
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(82.dp),
                    strokeWidth = 4.dp,
                    trackColor = AuroraColors.GlassWhite,
                    color = color,
                    strokeCap = StrokeCap.Round
                )
            }

            // Main glass circle
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .background(
                        brush = when {
                            isCompleted -> Brush.linearGradient(
                                colors = listOf(color, color.copy(alpha = 0.8f))
                            )
                            isLocked -> Brush.linearGradient(
                                colors = listOf(
                                    AuroraColors.GlassWhite,
                                    AuroraColors.GlassFrost.copy(alpha = 0.3f)
                                )
                            )
                            else -> Brush.linearGradient(
                                colors = listOf(
                                    AuroraColors.GlassFrost,
                                    AuroraColors.GlassHighlight
                                )
                            )
                        },
                        shape = CircleShape
                    )
                    .then(
                        if (!isLocked && !isCompleted) {
                            Modifier.border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(color, color.copy(alpha = 0.5f))
                                ),
                                shape = CircleShape
                            )
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isCompleted -> {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Abgeschlossen",
                            tint = AuroraColors.DeepSpaceBlue,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    isLocked -> {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Gesperrt",
                            tint = AuroraColors.SoftWhite.copy(alpha = 0.5f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    else -> {
                        Text(
                            text = lesson.lessonType.iconEmoji,
                            fontSize = 30.sp
                        )
                    }
                }
            }

            // Star indicator for completed
            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(26.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    AuroraColors.SunriseOrange,
                                    AuroraColors.CoralPink
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = AuroraColors.PureWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = lesson.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isCompleted) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = if (isLocked) {
                AuroraColors.SoftWhite.copy(alpha = 0.5f)
            } else {
                AuroraColors.PureWhite
            },
            modifier = Modifier.width(100.dp)
        )

        // XP indicator
        if (!isLocked) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "+${lesson.xpReward} XP",
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
