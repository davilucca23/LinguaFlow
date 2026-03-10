package com.linguaflow.app.presentation.ui.screens.lesson

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBounce
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linguaflow.app.presentation.ui.components.glass.GlassButton
import com.linguaflow.app.presentation.ui.components.glass.GlassOutlineButton
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import com.linguaflow.app.presentation.ui.theme.AuroraGradients
import com.linguaflow.app.presentation.ui.theme.glassCard
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Confetti particle for celebration animation.
 */
private data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val color: Color,
    val size: Float,
    val velocityX: Float,
    val velocityY: Float,
    val rotation: Float
)

/**
 * Screen shown when a lesson is completed - Aurora Glass Design.
 */
@Composable
fun LessonCompleteScreen(
    xpEarned: Int,
    accuracy: Float,
    correctAnswers: Int,
    totalExercises: Int,
    onContinue: () -> Unit,
    onRetry: () -> Unit,
    onNavigateToOverview: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showConfetti by remember { mutableStateOf(false) }
    var showTrophy by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showButtons by remember { mutableStateOf(false) }

    val trophyScale = remember { Animatable(0f) }

    // Confetti particles
    val confettiColors = listOf(
        AuroraColors.NeonCyan,
        AuroraColors.ElectricPurple,
        AuroraColors.SunriseOrange,
        AuroraColors.AuroraGreen,
        AuroraColors.SoftWhite
    )
    
    val particles = remember { mutableStateListOf<ConfettiParticle>() }

    LaunchedEffect(Unit) {
        // Generate confetti
        showConfetti = true
        repeat(60) {
            particles.add(
                ConfettiParticle(
                    x = Random.nextFloat() * 1000f,
                    y = -Random.nextFloat() * 200f,
                    color = confettiColors.random(),
                    size = Random.nextFloat() * 12f + 6f,
                    velocityX = Random.nextFloat() * 4f - 2f,
                    velocityY = Random.nextFloat() * 6f + 4f,
                    rotation = Random.nextFloat() * 360f
                )
            )
        }
        
        delay(200)
        showTrophy = true
        trophyScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 600,
                easing = EaseOutBounce
            )
        )
        delay(400)
        showStats = true
        delay(400)
        showButtons = true
    }

    // Animate XP counter
    val animatedXp by animateFloatAsState(
        targetValue = xpEarned.toFloat(),
        animationSpec = tween(1500, easing = FastOutSlowInEasing),
        label = "xpAnimation"
    )

    // Determine performance level
    val performanceEmoji = when {
        accuracy >= 0.9f -> "🏆"
        accuracy >= 0.7f -> "⭐"
        accuracy >= 0.5f -> "👍"
        else -> "💪"
    }

    val performanceTitle = when {
        accuracy >= 0.9f -> "Ausgezeichnet!"
        accuracy >= 0.7f -> "Sehr gut!"
        accuracy >= 0.5f -> "Gut gemacht!"
        else -> "Weiter üben!"
    }

    val performanceSubtitle = when {
        accuracy >= 0.9f -> "Perfekte Leistung! 🎉"
        accuracy >= 0.7f -> "Du machst große Fortschritte!"
        accuracy >= 0.5f -> "Guter Anfang!"
        else -> "Übung macht den Meister!"
    }

    val stars = when {
        accuracy >= 0.9f -> 3
        accuracy >= 0.7f -> 2
        accuracy >= 0.5f -> 1
        else -> 0
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AuroraColors.DeepSpaceBlue)
    ) {
        // Ambient background glows
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top cyan glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuroraColors.NeonCyan.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.3f, size.height * 0.1f),
                    radius = size.width * 0.6f
                ),
                center = Offset(size.width * 0.3f, size.height * 0.1f),
                radius = size.width * 0.6f
            )
            // Bottom purple glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuroraColors.ElectricPurple.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.8f, size.height * 0.9f),
                    radius = size.width * 0.5f
                ),
                center = Offset(size.width * 0.8f, size.height * 0.9f),
                radius = size.width * 0.5f
            )
            // Center gold glow for celebration
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuroraColors.SunriseOrange.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.35f),
                    radius = size.width * 0.4f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.35f),
                radius = size.width * 0.4f
            )
        }

        // Confetti overlay
        if (showConfetti) {
            ConfettiOverlay(particles = particles)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.15f))

            // Trophy/celebration
            AnimatedVisibility(
                visible = showTrophy,
                enter = scaleIn(tween(400)) + fadeIn()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Trophy emoji with glow
                    Box(
                        modifier = Modifier
                            .scale(trophyScale.value)
                            .size(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Glow behind trophy
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            AuroraColors.SunriseOrange.copy(alpha = 0.4f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                        Text(
                            text = performanceEmoji,
                            fontSize = 72.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Stars
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        repeat(3) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = if (index < stars) {
                                    AuroraColors.SunriseOrange
                                } else {
                                    AuroraColors.MutedWhite.copy(alpha = 0.3f)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = performanceTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = AuroraColors.SoftWhite
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = performanceSubtitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = AuroraColors.NeonCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Stats cards
            AnimatedVisibility(
                visible = showStats,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { 50 }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassStatCard(
                        modifier = Modifier.weight(1f),
                        emoji = "⭐",
                        value = "+${animatedXp.toInt()}",
                        label = "XP verdient",
                        accentColor = AuroraColors.NeonCyan
                    )
                    GlassStatCard(
                        modifier = Modifier.weight(1f),
                        emoji = "🎯",
                        value = "${(accuracy * 100).toInt()}%",
                        label = "Genauigkeit",
                        accentColor = AuroraColors.ElectricPurple
                    )
                    GlassStatCard(
                        modifier = Modifier.weight(1f),
                        emoji = "✅",
                        value = "$correctAnswers/$totalExercises",
                        label = "Richtig",
                        accentColor = AuroraColors.AuroraGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Streak reminder card
            AnimatedVisibility(
                visible = showStats,
                enter = fadeIn(tween(400, 200))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔥",
                            fontSize = 32.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Streak gehalten!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AuroraColors.SunriseOrange
                            )
                            Text(
                                text = "Komm morgen wieder für deinen Streak",
                                style = MaterialTheme.typography.bodySmall,
                                color = AuroraColors.SoftWhite.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.25f))

            // Action Buttons
            AnimatedVisibility(
                visible = showButtons,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { 100 }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Primary: Continue learning
                    GlassButton(
                        onClick = onContinue,
                        text = "▶ Weiter lernen",
                        gradient = AuroraGradients.CyanGradient,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Secondary: Retry mistakes (only if not perfect)
                    if (accuracy < 1f) {
                        GlassOutlineButton(
                            onClick = onRetry,
                            text = "🔄 Fehler üben",
                            accentColor = AuroraColors.ElectricPurple,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Tertiary: Back to overview
                    GlassOutlineButton(
                        onClick = onNavigateToOverview,
                        text = "🏠 Zur Übersicht",
                        accentColor = AuroraColors.MutedWhite,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Confetti animation overlay.
 */
@Composable
private fun ConfettiOverlay(particles: List<ConfettiParticle>) {
    var animationProgress by remember { mutableFloatStateOf(0f) }
    
    LaunchedEffect(Unit) {
        val startTime = System.currentTimeMillis()
        while (true) {
            val elapsed = (System.currentTimeMillis() - startTime) / 1000f
            animationProgress = elapsed
            delay(16) // ~60fps
            if (elapsed > 5f) break // Stop after 5 seconds
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val x = particle.x + particle.velocityX * animationProgress * 60
            val y = particle.y + particle.velocityY * animationProgress * 60 + 
                    0.5f * 9.8f * animationProgress * animationProgress * 30 // gravity
            
            if (y < size.height + 50) {
                drawCircle(
                    color = particle.color,
                    radius = particle.size,
                    center = Offset(x, y)
                )
            }
        }
    }
}

/**
 * Glass stat card for completion screen.
 */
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
                color = AuroraColors.SoftWhite.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}
