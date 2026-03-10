package com.linguaflow.app.presentation.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import com.linguaflow.app.presentation.ui.theme.AuroraGradients
import kotlinx.coroutines.delay
import kotlin.math.sin

/**
 * Feedback animation types for exercise responses.
 */
enum class FeedbackType {
    CORRECT,
    INCORRECT,
    STREAK_MILESTONE,
    LEVEL_UP,
    ACHIEVEMENT
}

/**
 * Shake animation modifier for incorrect answers.
 * Shakes the content horizontally to indicate error.
 */
@Composable
fun Modifier.shakeOnError(
    trigger: Boolean,
    onAnimationComplete: () -> Unit = {}
): Modifier {
    val shakeOffset = remember { Animatable(0f) }
    
    LaunchedEffect(trigger) {
        if (trigger) {
            // Quick shake animation
            repeat(4) {
                shakeOffset.animateTo(
                    targetValue = if (it % 2 == 0) 15f else -15f,
                    animationSpec = tween(50, easing = LinearEasing)
                )
            }
            shakeOffset.animateTo(0f, animationSpec = tween(50))
            onAnimationComplete()
        }
    }
    
    return this.graphicsLayer {
        translationX = shakeOffset.value
    }
}

/**
 * XP Popup that floats up and fades out.
 */
@Composable
fun XPPopup(
    xpAmount: Int,
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var animationState by remember { mutableStateOf(false) }
    
    val offsetY by animateFloatAsState(
        targetValue = if (animationState) -80f else 0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "xp_offset"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (animationState) 0f else 1f,
        animationSpec = tween(800, delayMillis = 200),
        label = "xp_alpha"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (animationState) 0.5f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "xp_scale"
    )
    
    LaunchedEffect(isVisible) {
        if (isVisible) {
            animationState = false
            delay(100)
            animationState = true
            delay(1000)
            onDismiss()
        }
    }
    
    if (isVisible) {
        Box(
            modifier = modifier
                .offset { IntOffset(0, offsetY.toInt()) }
                .alpha(alpha)
                .scale(scale)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            AuroraColors.NeonCyan.copy(alpha = 0.9f),
                            AuroraColors.ElectricPurple.copy(alpha = 0.9f)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "+$xpAmount",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "XP",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Correct answer feedback with checkmark animation.
 */
@Composable
fun CorrectAnswerFeedback(
    isVisible: Boolean,
    message: String = "Richtig!",
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "correct_scale"
    )
    
    if (isVisible) {
        Row(
            modifier = modifier
                .scale(scale)
                .clip(RoundedCornerShape(16.dp))
                .background(AuroraColors.SuccessGreen.copy(alpha = 0.15f))
                .border(1.dp, AuroraColors.SuccessGreen.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AuroraColors.SuccessGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Correct",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Text(
                text = message,
                color = AuroraColors.SuccessGreen,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Incorrect answer feedback with X animation.
 */
@Composable
fun IncorrectAnswerFeedback(
    isVisible: Boolean,
    correctAnswer: String? = null,
    message: String = "Nicht ganz!",
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "incorrect_scale"
    )
    
    if (isVisible) {
        Column(
            modifier = modifier
                .scale(scale)
                .clip(RoundedCornerShape(16.dp))
                .background(AuroraColors.ErrorRed.copy(alpha = 0.15f))
                .border(1.dp, AuroraColors.ErrorRed.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AuroraColors.ErrorRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Incorrect",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Text(
                    text = message,
                    color = AuroraColors.ErrorRed,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            if (correctAnswer != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Richtige Antwort:",
                        color = AuroraColors.TextSecondary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = correctAnswer,
                        color = AuroraColors.SuccessGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Streak milestone celebration.
 */
@Composable
fun StreakMilestoneCelebration(
    streakDays: Int,
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "streak_scale"
    )
    
    // Pulsing fire animation
    val infiniteTransition = rememberInfiniteTransition(label = "fire_pulse")
    val firePulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fire_pulse"
    )
    
    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(3000)
            onDismiss()
        }
    }
    
    if (isVisible) {
        Column(
            modifier = modifier
                .scale(scale)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            AuroraColors.WarningOrange.copy(alpha = 0.2f),
                            AuroraColors.ErrorRed.copy(alpha = 0.1f)
                        )
                    )
                )
                .border(
                    2.dp,
                    Brush.verticalGradient(
                        colors = listOf(
                            AuroraColors.WarningOrange,
                            AuroraColors.ErrorRed
                        )
                    ),
                    RoundedCornerShape(24.dp)
                )
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = "Streak",
                tint = AuroraColors.WarningOrange,
                modifier = Modifier
                    .size(64.dp)
                    .scale(firePulse)
            )
            
            Text(
                text = "$streakDays Tage Streak!",
                color = AuroraColors.WarningOrange,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = "Weiter so! 🔥",
                color = AuroraColors.TextSecondary,
                fontSize = 16.sp
            )
        }
    }
}

/**
 * Level up celebration animation.
 */
@Composable
fun LevelUpCelebration(
    newLevel: Int,
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "level_scale"
    )
    
    // Star rotation
    val infiniteTransition = rememberInfiniteTransition(label = "star_rotate")
    val starRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_rotation"
    )
    
    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(4000)
            onDismiss()
        }
    }
    
    if (isVisible) {
        Column(
            modifier = modifier
                .scale(scale)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraColors.NeonCyan.copy(alpha = 0.3f),
                            AuroraColors.ElectricPurple.copy(alpha = 0.2f),
                            AuroraColors.DeepSpaceBlue.copy(alpha = 0.9f)
                        )
                    )
                )
                .border(
                    2.dp,
                    AuroraGradients.CyanGradient,
                    RoundedCornerShape(24.dp)
                )
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Level Up",
                tint = AuroraColors.NeonCyan,
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer { rotationZ = starRotation }
            )
            
            Text(
                text = "LEVEL UP!",
                color = AuroraColors.NeonCyan,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            
            Text(
                text = "Level $newLevel",
                color = AuroraColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Bouncing animation modifier.
 */
@Composable
fun Modifier.bounceOnTrigger(trigger: Boolean): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (trigger) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioHighBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce"
    )
    
    return this.scale(scale)
}

/**
 * Pulse animation for important elements.
 */
@Composable
fun Modifier.pulseAnimation(): Modifier {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    
    return this.alpha(alpha)
}
